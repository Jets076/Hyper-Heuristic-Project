package com.aim.project.obr.instance.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.aim.project.obr.instance.Location;
import com.aim.project.obr.instance.OpenTopBusRoutingInstance;
import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.OBRInstanceReaderInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRInstanceReader implements OBRInstanceReaderInterface {

	@Override
	public OBRInstanceInterface readOBRInstanceFile(Path oPath, Random oRandom) {

        // TODO
        Location depot = null;
        ArrayList<Location> locations = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(oPath)) {

            String line;
            boolean read_depot = false;
            boolean read_POI = false;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if(line.isEmpty()) continue;
                if(line.startsWith("BUS_DEPOT_LOCATION")) {
                    read_depot = true;
                    read_POI = false;
                    continue;
                }

                if(line.startsWith("POINTS_OF_INTEREST")) {
                    read_depot = false;
                    read_POI = true;
                    continue;
                }

                if(line.startsWith("EOF")) {
                    break;
                }

                if(line.startsWith("NAME") || line.startsWith("COMMENT")) {
                    continue;
                }
                if(read_depot) {
                    String[] parts = line.split("\\s+");
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    depot = new Location((int) x,(int) y);
                    read_depot = false;
                    continue;
                }
                if(read_POI) {
                    String[] parts = line.split("\\s+");
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    locations.add(new Location((int) x,(int) y));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read file", e);
        }
        if(depot == null || locations.isEmpty()) {
            throw new RuntimeException("File Isn't OBR");
        }

        Location[] location_array = locations.toArray(new Location[0]);
        return new OpenTopBusRoutingInstance(
                location_array.length,
                location_array,
                depot,
                oRandom
        );
    }

    }

