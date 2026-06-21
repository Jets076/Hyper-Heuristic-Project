package com.aim.project.obr;

import AbstractClasses.HyperHeuristic;
import com.aim.project.obr.heuristics.*;
import com.aim.project.obr.instance.InitialisationMode;
import com.aim.project.obr.instance.Location;
import com.aim.project.obr.instance.reader.OBRInstanceReader;
import com.aim.project.obr.interfaces.*;

import AbstractClasses.ProblemDomain;
import com.aim.project.obr.solution.OBRSolution;

import javax.imageio.ImageIO;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRDomain extends ProblemDomain implements Visualisable, InLabPracticalExamInterface {
	ArrayList<HeuristicInterface> heuristics = new ArrayList<>(5);
	OBRInstanceInterface obr_instance;
	OBRSolutionInterface[] obr_memory;
	OBRSolutionInterface best_sol;
    public OBRDomain(long lSeed) {
		super(lSeed);

        // TODO
        //  recommend to create the heuristics here
		heuristics.add(new AdjacentSwap(rng));
		heuristics.add(new DavissHillClimbing(rng));
		heuristics.add(new NextDescent(rng));
		heuristics.add(new OrderCrossover(rng));
		heuristics.add(new PartiallyMappedCrossover(rng));
		heuristics.add(new Reinsertion(rng));
		heuristics.add(new RandomRestart(rng));

	}
	//OC, PMC doesn't go negative - include a failsafe to stop that?
	@Override
	public double applyHeuristic(int iHeuristicIndex, int iCurrentSolutionIndex, int iCandidateSolutionIndex) {

        // TODO
		HeuristicInterface heur_int = heuristics.get(iHeuristicIndex);

		OBRSolutionInterface candidate = this.obr_memory[iCurrentSolutionIndex].clone();
		heur_int.apply(candidate, depthOfSearch, intensityOfMutation);

		double obr_value = this.obr_instance.getOBRObjectiveFunction().getObjectiveFunctionValue(candidate.getSolutionRepresentation());
		candidate.setObjectiveFunctionValue((int) obr_value);
		this.obr_memory[iCandidateSolutionIndex] = candidate;
		updateBestSolution(iCandidateSolutionIndex);

        return obr_value;
	}

	@Override
	public double applyHeuristic(int iHeuristicIndex, int iParent1Index, int iParent2Index, int iCandidateIndex) {

        // TODO
		if(!(heuristics.get(iHeuristicIndex) instanceof CrossoverHeuristicInterface)) {
			throw new IllegalArgumentException("Wrong Heuristic type");
		}

		CrossoverHeuristicInterface cross_int = (CrossoverHeuristicInterface) this.heuristics.get(iHeuristicIndex);
		OBRSolutionInterface heur_child =
				this.obr_memory[iParent1Index].clone();
		cross_int.apply(
				this.obr_memory[iParent1Index],
				this.obr_memory[iParent2Index],
				heur_child,
				getDepthOfSearch(),
				getIntensityOfMutation()
		);
		double obr_value =
				this.obr_instance
						.getOBRObjectiveFunction()
						.getObjectiveFunctionValue(
								heur_child.getSolutionRepresentation()
						);

		heur_child.setObjectiveFunctionValue((int) obr_value);
		this.obr_memory[iCandidateIndex] = heur_child;
		updateBestSolution(iCandidateIndex);

		return obr_value;
	}

	@Override
	public String bestSolutionToString() {
        // TODO
		ArrayList<Location> route = obr_instance.getSolutionAsListOfLocations(best_sol);

		Location depot = obr_instance.getLocationOfBusDepot();

		StringBuilder best_string = new StringBuilder();
		best_string.append("(").append(depot.x()).append(",").append(depot.y()).append(") - ");
		for(int i = 0; i < route.size(); i++) {
			Location l = route.get(i);
			best_string.append("(").append(l.x()).append(",").append(l.y()).append(")");
			if(i < route.size() - 1) {
				best_string.append(" - ");
			}
		}
		best_string.append(" - (").append(depot.x()).append(",").append(depot.y()).append(")");
		return best_string.toString();
	}
	@Override
	public boolean compareSolutions(int iSolutionIndexA, int iSolutionIndexB) {

        // TODO
		if (this.obr_memory[iSolutionIndexA].getObjectiveFunctionValue() < this.obr_memory[iSolutionIndexB].getObjectiveFunctionValue()){
			return true;
		}
		else return false;
	}

	@Override
	public void copySolution(int iSolutionIndexFrom, int iSolutionIndexTo) {

        // TODO
        //  this should create a deep copy of the solution
		obr_memory[iSolutionIndexTo] = obr_memory[iSolutionIndexFrom].clone();

	}

	@Override
	public double getBestSolutionValue() {

		// TODO
		if (this.best_sol != null) {
			return this.best_sol.getObjectiveFunctionValue();
		}
		else return Double.MAX_VALUE;
	}
	
	@Override
	public double getFunctionValue(int iSolutionIndex) {


        // TODO
        return obr_memory[iSolutionIndex].getObjectiveFunctionValue();
	}

	@Override
	public int[] getHeuristicsOfType(HeuristicType oHeuristicType) {

        // TODO
		switch(oHeuristicType) {

			case MUTATION:
				return new int[] {0, 5};

			case CROSSOVER:
				return new int[] {3, 4};

			case LOCAL_SEARCH:
				return new int[] {1, 2, 6};

			default:
				return new int[] {};
		}
	}

	@Override
	public int[] getHeuristicsThatUseDepthOfSearch() {
		
		// TODO
		return new int[] {1, 2};
	}

	@Override
	public int[] getHeuristicsThatUseIntensityOfMutation() {

        // TODO
		return new int[] {0};
	}

	@Override
	public int getNumberOfHeuristics() {

        // TODO
        //  Note needs hard coding due to the design of HyFlex.
        //  The ProblemDomain class calls this method upon initialisation.
		return 7;
	}

	@Override
	public int getNumberOfInstances() {

        // TODO

		return 7;
	}

	@Override
	public void initialiseSolution(int iSolutionIndex) {
		OBRSolutionInterface sol_int = this.obr_instance.createSolution(InitialisationMode.RANDOM);
		double funt_val = getLoadedInstance().getOBRObjectiveFunction().getObjectiveFunctionValue(sol_int.getSolutionRepresentation());
		sol_int.setObjectiveFunctionValue((int) funt_val);
		this.obr_memory[iSolutionIndex] = sol_int;
		updateBestSolution(iSolutionIndex);
        // TODO
        //  don't forget this might be the best solution found so far!
    }

	@Override
	public void loadInstance(int iInstanceId) {
        // TODO
        //  I recommend using <code>public URL getResource(String name)</code> and tag the folder with the
        //  instance files as a resource to help with project portability.
		//instance = new com.aim.project.obr.instance.OpenTopBusRoutingInstance();
		URL inst_url = null;



		if (iInstanceId == 0){
			inst_url = getClass().getResource("/square.obr");
		}
		else if (iInstanceId == 1){
			inst_url = getClass().getResource("/libraries-15.obr");
		}
		else if (iInstanceId == 2){
			inst_url = getClass().getResource("/carparks-40.obr");
		}
		else if (iInstanceId == 3){
			inst_url = getClass().getResource("/tramstops-85.obr");
		}
		else if (iInstanceId == 4){
			inst_url = getClass().getResource("/grid.obr");
		}
		else if (iInstanceId == 5){
			inst_url = getClass().getResource("/clustered-pois.obr");
		}
		else if (iInstanceId == 6){
			inst_url = getClass().getResource("/chatgpt-instance-100-PoIs.obr");
		}
		else if (iInstanceId == 7){
			inst_url = getClass().getResource("/initialisation-instance.obr");
		}
		else if (iInstanceId == 8){
			inst_url = getClass().getResource("/unseen-instance.obr");
		}
		if (inst_url != null){
            try {
                Path instpath = Paths.get(inst_url.toURI());
				OBRInstanceReader obr_reader = new OBRInstanceReader();
				this.obr_instance = obr_reader.readOBRInstanceFile(instpath, rng);
				for(HeuristicInterface h : heuristics) {
					(h).setObjectiveFunction(
							obr_instance.getOBRObjectiveFunction()
					);
				}

            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }

        }



	}

	@Override
	public void setMemorySize(int iNewMemorySize) {
        // TODO
		this.obr_memory = new OBRSolutionInterface[iNewMemorySize];
	}

	@Override
	public String solutionToString(int iSolutionIndex) {
        // TODO
        return "Solution Value" + this.obr_memory[iSolutionIndex].getObjectiveFunctionValue();
	}

	@Override
	public String toString() {

		return "Open-top Bus Routing";
	}
	
	private void updateBestSolution(int iSolutionIndex) {

        // TODO
        //  be careful that the reference is not saved otherwise we may modify it accidentally elsewhere in the code.
		if (this.best_sol == null || this.obr_memory[iSolutionIndex].getObjectiveFunctionValue() < this.best_sol.getObjectiveFunctionValue()){
			this.best_sol = this.obr_memory[iSolutionIndex].clone();
			System.out.println(this.best_sol.getObjectiveFunctionValue());
		}
	}
	
	@Override
	public OBRInstanceInterface getLoadedInstance() {

		// TODO
		return this.obr_instance;
	}

	/**
	 * @return The integer array representing the ordering of the best solution.
	 */
	@Override
	public int[] getBestSolutionRepresentation() {

		// TODO
		return this.best_sol.getSolutionRepresentation().getSolutionRepresentation().clone();
	}

	@Override
	public Location[] getRouteOrderedByPoIs() {

		// TODO
		ArrayList<Location> poi_list = obr_instance.getSolutionAsListOfLocations(best_sol);
		return poi_list.toArray(new Location[0]);
	}

	public OBRSolutionInterface getBestSolution() {
        // TODO
        return this.best_sol;
	}

    /**
     * Should print the best solution found in the form:
     * (d_x,d_y) - (l_x0,l_y0) - ... - (l_x{n-1},l_y{n-1}) - (d_x,d_y)
     * where:
     * `d` is the (bus) depot
     * `l_xi` is the x-coordinate of the location in the i^th index in the solution.
     * `l_yi` is the y-coordinate of the location in the i^th index in the solution.
     * <p>
     * For example:
     * (0,0) - (1,1) - (2,2) - (3,3) - (4,4) - (0,0)
     */
    @Override
    public void printBestSolutionFound() {
		System.out.println(bestSolutionToString());
        // TODO
    }

    /**
     * Prints the objective value of the best solution found.
     */
    @Override
    public void printObjectiveValueOfTheBestSolutionFound() {

        // TODO
		System.out.println(getBestSolutionValue());
    }

    /**
     * Should print the initial solution:
     * (d_x,d_y) - (l_x0,l_y0) - ... - (l_x{n-1},l_y{n-1}) - (d_x,d_y)
     * where:
     * `d` is the (bus) depot
     * `l_xi` is the x-coordinate of the location in the i^th index in the solution.
     * `l_yi` is the y-coordinate of the location in the i^th index in the solution.
     * <p>
     * For example:
     * (0,0) - (2,2) - (1,1) - (3,3) - (4,4) - (0,0)
     */
    @Override
    public void printInitialSolution() {

        // TODO
		if(obr_memory[0] != null){
			ArrayList<Location> route = obr_instance.getSolutionAsListOfLocations(obr_memory[0]);
			Location depot = obr_instance.getLocationOfBusDepot();
			StringBuilder initial_string = new StringBuilder();

			initial_string.append("(").append(depot.x()).append(",").append(depot.y()).append(") - ");


			for(int i = 0; i < route.size(); i++) {

				Location l = route.get(i);

				initial_string.append("(").append(l.x()).append(",").append(l.y()).append(")");

				if(i < route.size() - 1) {
					initial_string.append(" - ");
				}
			}

			initial_string.append(" - (")
					.append(depot.x())
					.append(",")
					.append(depot.y())
					.append(")");

			System.out.println(initial_string.toString());		}
    }
}
