package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class AdjacentSwap extends HeuristicOperators implements HeuristicInterface {

	public AdjacentSwap(Random oRandom) {

		super(oRandom);
	}

    /**
     * TODO - delta evaluation
     *
     * @param oSolution The solution to which the heuristic is applied. This solution may be modified during the method execution.
     * @param dDepthOfSearch The parameter controlling the extent or depth of exploration performed during the heuristic's application.
     * @param dIntensityOfMutation The parameter controlling the extent or intensity of changes introduced by the heuristic.
     * @return
     */
	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {
		int num_swaps = 0;
        // TODO
		if (dIntensityOfMutation < 0.2 && dIntensityOfMutation != 0){
			num_swaps  = 1;
		}
		else if (dIntensityOfMutation < 0.4 && dIntensityOfMutation >= 0.2){
			num_swaps  = 2;
		}
		else if (dIntensityOfMutation < 0.6 && dIntensityOfMutation >= 0.4){
			num_swaps  = 4;
		}
		else if (dIntensityOfMutation < 0.8 && dIntensityOfMutation >= 0.6){
			num_swaps  = 8;
		}
		else if (dIntensityOfMutation < 1.0 && dIntensityOfMutation >= 0.8){
			num_swaps  = 16;
		}
		else if (dIntensityOfMutation == 1){
			num_swaps  = 32;
		}
		int[] solution = oSolution.getSolutionRepresentation().getSolutionRepresentation();
		int random_value;
		int temp_value;
		for(int i = 0; i <= num_swaps; i++){
			random_value = m_oRandom.nextInt(solution.length-1);
			if (random_value == solution.length-1){
				temp_value = solution[random_value];
				solution[random_value] = solution[0];
				solution[0] = temp_value;
			}
			else{
				temp_value = solution[random_value];
				solution[random_value] = solution[random_value + 1];
				solution[random_value + 1] = temp_value;
			}
		}
		oSolution.getSolutionRepresentation().setSolutionRepresentation(solution);
		oSolution.setObjectiveFunctionValue( m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation()) );


		return m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
	}

	@Override
	public boolean isCrossover() {

		// TODO
		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		// TODO
		return true;
	}

	@Override
	public boolean usesDepthOfSearch() {

		// TODO
		return false;
	}

}
