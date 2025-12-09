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

    public TrafficLight getModel() {
        return trafficLight;
    }

    public void readFromSUMO() throws Exception {		// Read the real traffic-light state from SUMO and synchronizes core feature
        String sumoState = (String) sumoConn.do_job_get(
                Trafficlight.getRedYellowGreenState(trafficLight.getId())
        );

        char c = sumoState.charAt(0); 				// First signal controls the logic

        switch (c) {
            case 'g': case 'G':
                trafficLight.setGreenDuration(trafficLight.getState() == TrafficLight.State.GREEN ? 0 : trafficLight.getState().ordinal());
                break;

            case 'y': case 'Y':
                trafficLight.setYellowDuration(trafficLight.getState() == TrafficLight.State.YELLOW ? 0 : trafficLight.getState().ordinal());
                break;

            default:
                trafficLight.setRedDuration(trafficLight.getState() == TrafficLight.State.RED ? 0 : trafficLight.getState().ordinal());
        }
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
