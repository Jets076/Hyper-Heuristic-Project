package com.aim.project.obr.instance;


import java.util.ArrayList;
import java.util.Random;

import com.aim.project.obr.OBRObjectiveFunction;
import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.solution.OBRSolution;
import com.aim.project.obr.solution.SolutionRepresentation;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OpenTopBusRoutingInstance implements OBRInstanceInterface {

    private final int m_iNumberOfLocations;
    private final Location[] m_aoLocations;
    private final Location m_oBusDepotLocation;
    private final Random m_oRandom;
    private final ObjectiveFunctionInterface m_oObjectiveFunction;

    public OpenTopBusRoutingInstance(int iNumberOfLocations, Location[] aoLocations, Location oBusDepotLocation, Random oRandom) {

        this.m_iNumberOfLocations = iNumberOfLocations;
        this.m_aoLocations = aoLocations;
        this.m_oBusDepotLocation = oBusDepotLocation;
        this.m_oRandom = oRandom;
        this.m_oObjectiveFunction = new OBRObjectiveFunction(this);
    }

	@Override
	public OBRSolution createSolution(InitialisationMode mode) {

        // TODO
        int[] representation = new int[m_iNumberOfLocations];

        for(int i = 0; i < m_iNumberOfLocations; i++) {
            representation[i] = i;
        }

        if(mode == InitialisationMode.RANDOM) {
            for(int i = 0; i < m_iNumberOfLocations; i++) {
                int random_int = m_oRandom.nextInt(m_iNumberOfLocations);
                int temp = representation[i];
                representation[i] = representation[random_int];
                representation[random_int] = temp;
            }
        }
        else if(mode == InitialisationMode.CONSTRUCTIVE) {

            boolean[] visited = new boolean[m_iNumberOfLocations];

            Location current = m_oBusDepotLocation;
            for(int i = 0; i < m_iNumberOfLocations; i++) {
                double bestDistance = Double.MAX_VALUE;
                ArrayList<Integer> bestCandidates = new ArrayList<>();
                for(int j = 0; j < m_iNumberOfLocations; j++) {
                    if(visited[j]) continue;
                    Location candidate = m_aoLocations[j];
                    double dx = current.x() - candidate.x();
                    double dy = current.y() - candidate.y();
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    if(dist < bestDistance) {
                        bestDistance = dist;
                        bestCandidates.clear();
                        bestCandidates.add(j);
                    }
                    else if(dist == bestDistance) {
                        bestCandidates.add(j);
                    }
                }
                int chosenIndex = bestCandidates.get(
                        m_oRandom.nextInt(bestCandidates.size())
                );
                representation[i] = chosenIndex;
                visited[chosenIndex] = true;
                current = m_aoLocations[chosenIndex];
            }
        }
        SolutionRepresentation solRep = new SolutionRepresentation(representation);
        return new OBRSolution(solRep,m_oObjectiveFunction.getObjectiveFunctionValue(solRep));
    }


    @Override
	public ObjectiveFunctionInterface getOBRObjectiveFunction() {

        // TODO
		return this.m_oObjectiveFunction;
	}

	@Override
	public int getNumberOfLocations() {

        // TODO
        return m_iNumberOfLocations;
	}

	@Override
	public Location getLocationForPoI(int iPointOfInterestId) {



        // TODO
        return m_aoLocations[iPointOfInterestId];
	}

	@Override
	public Location getLocationOfBusDepot() {

        // TODO
        return this.m_oBusDepotLocation;
	}

	@Override
	public ArrayList<Location> getSolutionAsListOfLocations(OBRSolutionInterface oSolution) {
        // TODO
        ArrayList<Location> loc_list = new ArrayList<>();
        int[] sol_reps = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        loc_list.add(m_oBusDepotLocation);
        for (int i = 0; i < sol_reps.length; i++){
            loc_list.add(m_aoLocations[sol_reps[i]]);
        }
        loc_list.add(m_oBusDepotLocation);

        return loc_list;
    }
}
