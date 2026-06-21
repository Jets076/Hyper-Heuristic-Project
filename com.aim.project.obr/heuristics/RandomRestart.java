package com.aim.project.obr.heuristics;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

import java.util.Random;


/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class RandomRestart extends HeuristicOperators implements HeuristicInterface {
	private final NextDescent hillClimber;
	public RandomRestart(Random oRandom) {
	
		super(oRandom);
		this.hillClimber = new NextDescent(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

		// TODO
		int num_restarts = 0;
		if (dDepthOfSearch < 0.2 && dDepthOfSearch != 0){
			num_restarts  = 1;
		}
		else if (dDepthOfSearch < 0.4 && dDepthOfSearch >= 0.2){
			num_restarts  = 2;
		}
		else if (dDepthOfSearch < 0.6 && dDepthOfSearch >= 0.4){
			num_restarts  = 3;
		}
		else if (dDepthOfSearch < 0.8 && dDepthOfSearch >= 0.6){
			num_restarts  = 4;
		}
		else if (dDepthOfSearch <= 1.0 && dDepthOfSearch >= 0.8){
			num_restarts  = 5;
		}
		int best_cost = oSolution.getObjectiveFunctionValue();
		int[] best_solrep = oSolution.getSolutionRepresentation().getSolutionRepresentation().clone();
        for(int i = 0; i < num_restarts; i++) {
			random_sol(oSolution);
			int current_cost = m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
			oSolution.setObjectiveFunctionValue(current_cost);
			hillClimber.setObjectiveFunction(m_oObjectiveFunction);
			current_cost = hillClimber.apply(oSolution, dDepthOfSearch, dIntensityOfMutation);
			if(current_cost < best_cost) {
				best_cost = current_cost;
				best_solrep = oSolution.getSolutionRepresentation().getSolutionRepresentation().clone();
			}
		}
		oSolution.getSolutionRepresentation().setSolutionRepresentation(best_solrep);
		oSolution.setObjectiveFunctionValue(best_cost);
		return best_cost;
	}


	@Override
	public boolean isCrossover() {

		// TODO
		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		// TODO
		return false;
	}

	@Override
	public boolean usesDepthOfSearch() {

		// TODO
		return true;
	}
	void random_sol(OBRSolutionInterface obr_solution){
		int[] solution_rep = obr_solution.getSolutionRepresentation().getSolutionRepresentation();
		for (int i = 0; i < solution_rep.length; i++){
			int random_value = m_oRandom.nextInt(solution_rep.length);
			int temp_value = solution_rep[random_value];
			solution_rep[random_value] = solution_rep[i];
			solution_rep[i] = temp_value;

		}
	}
}
