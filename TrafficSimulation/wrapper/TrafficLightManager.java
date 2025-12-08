package wrapper;

import cores.TrafficLight;
import de.tudresden.sumo.cmd.Trafficlight;
import it.polito.appeal.traci.SumoTraciConnection;

import java.util.List;

public class TrafficLightManager {

    private final SumoTraciConnection sumo;
    private final TrafficLight model;

    public TrafficLightManager(SumoTraciConnection conn, TrafficLight model) {
        this.sumo = conn;
        this.model = model;
    }

    public static TrafficLightManager fromNetworkFile(SumoTraciConnection conn, String netXml, int red, int yellow, int green) {
        List<String> ids = SumoNetworkLoader.loadTrafficLightIds(netXml);

        if (ids.isEmpty())
            throw new RuntimeException("No traffic lights found in network file: " + netXml);

        String id = ids.get(0);
        System.out.println("Using Traffic Light: " + id);

        return new TrafficLightManager(conn, new TrafficLight(id, red, yellow, green));
    }

    public TrafficLight getModel() { return model; }

    public void readFromSUMO() throws Exception {
        String stateString = (String) sumo.do_job_get(
                Trafficlight.getRedYellowGreenState(model.getId())
        );

        // Use first signal head as representative
        char first = stateString.charAt(0);
        model.applySUMOChar(first);
    }

    public void writeToSUMO() throws Exception {
        String current = (String) sumo.do_job_get(
                Trafficlight.getRedYellowGreenState(model.getId())
        );

        char c = model.toSUMO();

        StringBuilder full = new StringBuilder();		// Build full string
        for (int i = 0; i < current.length(); i++)
            full.append(c);

        sumo.do_job_set(
                Trafficlight.setRedYellowGreenState(model.getId(), full.toString())
        );
    }

    public void toggle() throws Exception {			// toggle state manually in GUI
        model.toggleState();
        writeToSUMO();
    }

    public void updateAutomatic() throws Exception {		// update state automatically 
        model.update();
        writeToSUMO();
    }
}
