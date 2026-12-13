package iscot.dashboard;

import iscot.client.Client;
import iscot.client.actuator.AirConditioner;
import iscot.client.actuator.Irrigation;
import iscot.client.actuator.Light;
import iscot.client.actuator.Ventilator;
import iscot.client.deciders.IrrigationDecider;
import iscot.client.deciders.LightingDecider;
import iscot.client.deciders.TemperatureDecider;
import iscot.client.deciders.VentilationDecider;
import iscot.client.sensors.GroundMoistureSensor;
import iscot.client.sensors.HumiditySensor;
import iscot.client.sensors.LightSensor;
import iscot.client.sensors.TemperatureSensor;
import iscot.enums.Type;

public enum DeviceKind {
    TEMPERATURE_SENSOR("Sensor de temperatura", Type.SENSOR, TemperatureSensor.class),
    HUMIDITY_SENSOR("Sensor de humidade do ar", Type.SENSOR, HumiditySensor.class),
    LIGHT_SENSOR("Sensor de luminosidade", Type.SENSOR, LightSensor.class),
    GROUND_MOISTURE_SENSOR("Sensor de humidade do solo", Type.SENSOR, GroundMoistureSensor.class),

    TEMPERATURE_DECIDER("Decisor de temperatura", Type.DECIDER, TemperatureDecider.class),
    VENTILATION_DECIDER("Decisor de ventilação", Type.DECIDER, VentilationDecider.class),
    LIGHTING_DECIDER("Decisor de iluminação", Type.DECIDER, LightingDecider.class),
    IRRIGATION_DECIDER("Decisor de rega", Type.DECIDER, IrrigationDecider.class),

    AIR_CONDITIONER("Ar condicionado", Type.ACTUATOR, AirConditioner.class),
    VENTILATOR("Ventilador", Type.ACTUATOR, Ventilator.class),
    LIGHT("Lâmpada", Type.ACTUATOR, Light.class),
    IRRIGATION("Rega", Type.ACTUATOR, Irrigation.class);

    private final String label;
    private final Type type;
    private final Class<? extends Client> clientClass;

    private DeviceKind(String label, Type type, Class<? extends Client> clientClass) {
        this.label = label;
        this.type = type;
        this.clientClass = clientClass;
    }

    public Type getType() {
        return type;
    }

    public Class<? extends Client> getClientClass() {
        return clientClass;
    }

    @Override
    public String toString() {
        return label;
    }
}
