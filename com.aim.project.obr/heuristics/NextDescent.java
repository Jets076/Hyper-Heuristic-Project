package com.aim.project.obr.heuristics;


import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;


/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class NextDescent extends HeuristicOperators implements HeuristicInterface {

	public NextDescent(Random oRandom) {
	
		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

		// TODO
		int num_iterations = 0;
		if (dDepthOfSearch < 0.2 && dDepthOfSearch != 0){
			num_iterations  = 1;
		}
		else if (dDepthOfSearch < 0.4 && dDepthOfSearch >= 0.2){
			num_iterations  = 2;
		}
		else if (dDepthOfSearch < 0.6 && dDepthOfSearch >= 0.4){
			num_iterations  = 3;
		}
		else if (dDepthOfSearch < 0.8 && dDepthOfSearch >= 0.6){
			num_iterations  = 4;
		}
		else if (dDepthOfSearch <= 1.0 && dDepthOfSearch >= 0.8){
			num_iterations  = 5;
		}
		int[] solution = oSolution.getSolutionRepresentation().getSolutionRepresentation();

		int present_cost = oSolution.getObjectiveFunctionValue();

		for(int i = 0; i < num_iterations; i++) {
			boolean gotten_better = true;
			while(gotten_better) {
				gotten_better = false;
				int start_index = m_oRandom.nextInt(solution.length);
				for(int j = 0; j < solution.length; j++) {
					int first_val = (start_index + j) % solution.length;
					int next_val = (first_val + 1) % solution.length;
					int temp_value = solution[first_val];
					solution[first_val] = solution[next_val];
					solution[next_val] = temp_value;

					oSolution.getSolutionRepresentation()
							.setSolutionRepresentation(solution);

					int new_cost =
							m_oObjectiveFunction.getObjectiveFunctionValue(
									oSolution.getSolutionRepresentation()
							);
					if(new_cost < present_cost) {

						present_cost = new_cost;
						gotten_better = true;
						break;
					}
					temp_value = solution[first_val];
					solution[first_val] = solution[next_val];
					solution[next_val] = temp_value;
				}
			}
		}

		oSolution.setObjectiveFunctionValue(present_cost);
		return present_cost;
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
}
