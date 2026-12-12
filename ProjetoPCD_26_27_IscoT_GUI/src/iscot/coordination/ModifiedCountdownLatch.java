package iscot.coordination;

public class ModifiedCountdownLatch {
	private int count;
	
	
    public ModifiedCountdownLatch(int count) {
    	if(count < 0) throw new IllegalArgumentException("Valor do count não pode ser negativo");
    	this.count = count;
    }

    public synchronized void countdown() {
    	if(count == 0) return;
    	if(--count == 0) notifyAll();
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {
    }
}