package iscot.dashboard;

import java.util.ArrayList;
import java.util.List;

import iscot.enums.Areas;
import iscot.utils.Utils;

public final class DeviceConfig {
    private final DeviceKind kind;
    private final Areas area;
    private final String value;
    private final String duration;

    public DeviceConfig(DeviceKind kind, Areas area, String value, String duration) {
        this.kind = kind;
        this.area = area;
        this.value = value.trim().replace(',', '.');
        this.duration = duration.trim();
        validate();
    }

    private void validate() {
        if (kind == null || area == null) throw new IllegalArgumentException("Escolhe o dispositivo e a divisão.");
        switch (kind) {
        case TEMPERATURE_DECIDER:
            if (!Utils.isValidTemperature(value))
                throw new IllegalArgumentException("Indica uma temperatura de 16 a 30 °C, em passos de 0,5 °C.");
            break;
        case LIGHTING_DECIDER:
            if (!Utils.isValidLight(value))
                throw new IllegalArgumentException("A luminosidade deve estar entre 0 e 1000 lux.");
            break;
        case VENTILATION_DECIDER:
        case IRRIGATION_DECIDER:
            if (!Utils.isValidPercentage(value))
                throw new IllegalArgumentException("A humidade deve estar entre 0 e 100 %.");
            if (kind == DeviceKind.IRRIGATION_DECIDER && !Utils.isValidDuration(duration))
                throw new IllegalArgumentException("A duração deve ser um número inteiro positivo de segundos.");
            break;
        case GROUND_MOISTURE_SENSOR:
        case IRRIGATION:
            if (!Utils.isValidZone(value)) throw new IllegalArgumentException("Escolhe a zona 1, 2 ou 3.");
            break;
        default:
            if (!value.isEmpty()) throw new IllegalArgumentException("Este dispositivo não recebe um valor extra.");
        }
        if (kind != DeviceKind.IRRIGATION_DECIDER && !duration.isEmpty())
            throw new IllegalArgumentException("Só o decisor de rega recebe uma duração.");
    }

    public DeviceKind getKind() {
        return kind;
    }

    public Areas getArea() {
        return area;
    }

    public boolean hasZone() {
        return kind == DeviceKind.IRRIGATION || kind == DeviceKind.GROUND_MOISTURE_SENSOR;
    }

    // Ao completar um cenário, mantém os parâmetros de quem já está em execução.
    public boolean samePosition(DeviceConfig other) {
        return kind == other.kind && area == other.area
                && (!hasZone() || Integer.parseInt(value) == Integer.parseInt(other.value));
    }

    public List<String> getArguments(String address, String port) {
        List<String> args = new ArrayList<>();
        args.add(address);
        args.add(port);
        args.add(area.name());
        if (!value.isEmpty()) args.add(value);
        if (!duration.isEmpty()) args.add(duration);
        return args;
    }

    public String getSettings() {
        String number = value.replace('.', ',');
        switch (kind) {
        case TEMPERATURE_DECIDER: return number + " °C";
        case LIGHTING_DECIDER: return number + " lux";
        case VENTILATION_DECIDER: return number + " %";
        case IRRIGATION_DECIDER: return number + " %  /  " + duration + " s";
        case GROUND_MOISTURE_SENSOR:
        case IRRIGATION: return "Zona " + number;
        default: return "—";
        }
    }

    public static String areaName(Areas area) {
        switch (area) {
        case Kitchen: return "Cozinha";
        case LivingRoom: return "Sala";
        case BedRoom: return "Quarto";
        case Garden: return "Jardim";
        default: return area.name();
        }
    }

    public static List<DeviceConfig> initialSetup() {
        List<DeviceConfig> list = new ArrayList<>();
        Areas room = Areas.LivingRoom;
        list.add(new DeviceConfig(DeviceKind.LIGHT, room, "", ""));
        list.add(new DeviceConfig(DeviceKind.VENTILATOR, room, "", ""));
        list.add(new DeviceConfig(DeviceKind.AIR_CONDITIONER, room, "", ""));
        for (int i = 1; i <= 3; i++)
            list.add(new DeviceConfig(DeviceKind.IRRIGATION, Areas.Garden, String.valueOf(i), ""));

        list.add(new DeviceConfig(DeviceKind.LIGHTING_DECIDER, room, "300", ""));
        list.add(new DeviceConfig(DeviceKind.VENTILATION_DECIDER, room, "65", ""));
        list.add(new DeviceConfig(DeviceKind.TEMPERATURE_DECIDER, room, "22", ""));
        list.add(new DeviceConfig(DeviceKind.IRRIGATION_DECIDER, Areas.Garden, "40", "10"));

        list.add(new DeviceConfig(DeviceKind.LIGHT_SENSOR, room, "", ""));
        list.add(new DeviceConfig(DeviceKind.HUMIDITY_SENSOR, room, "", ""));
        list.add(new DeviceConfig(DeviceKind.TEMPERATURE_SENSOR, room, "", ""));
        for (int i = 1; i <= 3; i++)
            list.add(new DeviceConfig(DeviceKind.GROUND_MOISTURE_SENSOR, Areas.Garden, String.valueOf(i), ""));
        return list;
    }
}
