package iscot.dashboard;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import iscot.enums.Type;
import iscot.utils.Utils;

public class ProcessManager {
    // A chave é o próprio processo. Nunca procuramos Java pelo nome ou pelo PID.
    private final Map<Process, DeviceConfig> clients = new LinkedHashMap<>();
    private final Consumer<String> log;
    private boolean closed;

    public ProcessManager(Consumer<String> log) {
        this.log = log;
    }

    public synchronized Map<Process, DeviceConfig> snapshot() {
        Map<Process, DeviceConfig> active = new LinkedHashMap<>();
        for (Process p : clients.keySet()) {
            if (p.isAlive()) active.put(p, clients.get(p));
        }
        return active;
    }

    public static void validateServer(String address, String port) {
        if (address.isEmpty() || address.matches(".*\\s.*"))
            throw new IllegalArgumentException("Indica um endereço ou nome do servidor, por exemplo localhost.");
        if (!Utils.isValidPort(port))
            throw new IllegalArgumentException("Indica um porto entre 1025 e 65535.");
    }

    private ProcessBuilder createBuilder(DeviceConfig config, String address, String port) {
        File bin = new File(System.getProperty("java.home"), "bin");
        File java = new File(bin, File.separatorChar == '\\' ? "javaw.exe" : "java");
        List<String> command = new ArrayList<>();
        command.add(java.getAbsolutePath());
        command.add("-Dfile.encoding=UTF-8");
        command.add("-Dstdout.encoding=UTF-8");
        command.add("-Dstderr.encoding=UTF-8");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(config.getKind().getClientClass().getName());
        command.addAll(config.getArguments(address, port));
        return new ProcessBuilder(command).redirectErrorStream(true);
    }

    public synchronized Process start(DeviceConfig config, String address, String port) throws IOException {
        if (closed) throw new IllegalStateException("O painel está a fechar.");
        validateServer(address, port);
        if (config.getKind().getType() == Type.DECIDER && contains(config))
            throw new IllegalArgumentException("Já existe um decisor deste tipo nesta divisão. Remove-o antes de alterar o limite.");

        Process process = createBuilder(config, address, port).start();
        clients.put(process, config);
        String name = config.getKind() + " · " + DeviceConfig.areaName(config.getArea()) + " · PID " + process.pid();
        log.accept("Arranque solicitado — " + name);
        Thread monitor = new Thread(() -> monitor(process, name), "IscoT-" + process.pid());
        monitor.setDaemon(true);
        monitor.start();
        return process;
    }

    private synchronized boolean contains(DeviceConfig config) {
        for (DeviceConfig active : snapshot().values()) {
            if (active.samePosition(config)) return true;
        }
        return false;
    }

    public int loadInitialSetup(String address, String port) throws IOException {
        int count = 0;
        for (DeviceConfig config : DeviceConfig.initialSetup()) {
            synchronized (this) {
                if (closed) break;
                if (contains(config)) continue;
                start(config, address, port);
                count++;
            }
        }
        return count;
    }

    // Drenar a saída evita que um processo fique bloqueado ao encher o seu pipe.
    private void monitor(Process process, String name) {
        try (BufferedReader input = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean reported = false;
            while ((line = input.readLine()) != null) {
                System.out.println("[" + name + "] " + line);
                if (!reported && (line.contains("Exception") || line.contains("Error") || line.contains("Invalid arguments"))) {
                    log.accept(name + " — " + line);
                    reported = true;
                }
            }
        } catch (IOException e) {
            // destroy() também pode fechar o canal de saída.
            if (!"Stream closed".equals(e.getMessage()) && process.isAlive())
                System.err.println(name + " — " + e.getMessage());
        }
        try {
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        synchronized (this) {
            clients.remove(process);
            notifyAll();
        }
        log.accept("Terminado — " + name);
    }

    public void stop(Process process) {
        synchronized (this) {
            if (!clients.containsKey(process)) return;
        }
        List<Process> selected = new ArrayList<>();
        selected.add(process);
        terminate(selected);
    }

    public void stopAll() {
        terminate(new ArrayList<>(snapshot().keySet()));
    }

    public void close() {
        synchronized (this) {
            closed = true;
        }
        stopAll();
    }

    private void terminate(List<Process> selected) {
        for (Process p : selected) {
            if (p.isAlive()) p.destroy();
        }
        waitForExit(selected);
        for (Process p : selected) {
            if (p.isAlive()) p.destroyForcibly();
        }
        waitForExit(selected);
        for (Process p : selected) {
            if (p.isAlive()) throw new IllegalStateException("O processo " + p.pid() + " continua ativo.");
        }
    }

    private synchronized void waitForExit(List<Process> selected) {
        long end = System.nanoTime() + 2000000000L;
        for (Process p : selected) {
            while (p.isAlive()) {
                long remaining = end - System.nanoTime();
                if (remaining <= 0) return;
                try {
                    wait(Math.max(1, remaining / 1000000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
