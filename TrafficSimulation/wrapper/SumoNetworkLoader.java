package wrapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class SumoNetworkLoader {
    public static List<String> loadTrafficLightIds(String netXmlPath) {
        List<String> ids = new ArrayList<>();

        try {
            File file = new File(netXmlPath);

            if (!file.exists())
                throw new RuntimeException("Network file does not exist: " + netXmlPath);

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);

            doc.getDocumentElement().normalize();

            // Read <junction type="traffic_light">
            NodeList junctions = doc.getElementsByTagName("junction");
            for (int i = 0; i < junctions.getLength(); i++) {
                Element e = (Element) junctions.item(i);
                if ("traffic_light".equals(e.getAttribute("type"))) {
                    ids.add(e.getAttribute("id"));
                }
            }

            // Read <tlLogic id="…">
            NodeList logics = doc.getElementsByTagName("tlLogic");
            for (int i = 0; i < logics.getLength(); i++) {
                Element e = (Element) logics.item(i);
                ids.add(e.getAttribute("id"));  // Avoid duplicates later
            }

            // Remove duplicates
            return ids.stream().distinct().toList();

        } catch (Exception e) {
            throw new RuntimeException("Failed to read network file: " + e.getMessage());
        }
    }

    public static List<String> loadEdgeIds(String netXmlPath) {
        List<String> ids = new ArrayList<>();
        try {
            File file = new File(netXmlPath);
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            doc.getDocumentElement().normalize();

            NodeList edges = doc.getElementsByTagName("edge");
            for (int i = 0; i < edges.getLength(); i++) {
                Element e = (Element) edges.item(i);
                ids.add(e.getAttribute("id"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ids;
    }

    public static List<String> loadRouteIds(String rouXmlPath) {
        List<String> ids = new ArrayList<>();
        try {
            File file = new File(rouXmlPath);
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            doc.getDocumentElement().normalize();

            NodeList routes = doc.getElementsByTagName("route");
            for (int i = 0; i < routes.getLength(); i++) {
                Element e = (Element) routes.item(i);
                ids.add(e.getAttribute("id"));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ids;
    }
}