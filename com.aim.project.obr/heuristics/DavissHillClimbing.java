package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;


/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class DavissHillClimbing extends HeuristicOperators implements HeuristicInterface {

	public DavissHillClimbing(Random oRandom) {
	
		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

		// TODO
		int num_iterateions = 0;
		if (dDepthOfSearch < 0.2 && dDepthOfSearch != 0){
			num_iterateions  = 1;
		}
		else if (dDepthOfSearch < 0.4 && dDepthOfSearch >= 0.2){
			num_iterateions  = 2;
		}
		else if (dDepthOfSearch < 0.6 && dDepthOfSearch >= 0.4){
			num_iterateions  = 3;
		}
		else if (dDepthOfSearch < 0.8 && dDepthOfSearch >= 0.6){
			num_iterateions  = 4;
		}
		else if (dDepthOfSearch <= 1.0 && dDepthOfSearch >= 0.8){
			num_iterateions  = 5;
		}
		int[] solution = oSolution.getSolutionRepresentation().getSolutionRepresentation();
		int temp_value;
		int current_cost = oSolution.getObjectiveFunctionValue();
		for(int it = 0; it < num_iterateions; it++) {
			boolean solution_better = true;
			while(solution_better) {
				solution_better = false;
				int[] index_list = new int[solution.length - 1];
				for(int i = 0; i < solution.length - 1; i++) {
					index_list[i] = i;
				}
				for(int i = index_list.length - 1; i > 0; i--) {
					int j = m_oRandom.nextInt(i + 1);
					int temp = index_list[i];
					index_list[i] = index_list[j];
					index_list[j] = temp;
				}
				for(int idx : index_list) {
					temp_value = solution[idx];
					solution[idx] = solution[idx + 1];
					solution[idx + 1] = temp_value;
					oSolution.getSolutionRepresentation().setSolutionRepresentation(solution);
					int newCost = m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
					if(newCost < current_cost) {
						current_cost = newCost;
						solution_better = true;
						break;
					} else {
						temp_value = solution[idx];
						solution[idx] = solution[idx + 1];
						solution[idx + 1] = temp_value;
					}
				}
			}
		}
		oSolution.setObjectiveFunctionValue(current_cost);
		return current_cost;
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
