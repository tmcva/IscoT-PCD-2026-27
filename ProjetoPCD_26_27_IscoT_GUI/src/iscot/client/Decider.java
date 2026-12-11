package iscot.client;

import iscot.events.SensorEvent;

import java.io.IOException;

import iscot.events.HighLevelOrderEvent;

public abstract class Decider extends Client {

	
	protected abstract HighLevelOrderEvent decide(SensorEvent event) throws IOException;
}
