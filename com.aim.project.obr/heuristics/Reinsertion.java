package com.aim.project.obr.heuristics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class Reinsertion extends HeuristicOperators implements HeuristicInterface {


	public Reinsertion(Random oRandom) {

		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
		int num_reinsertions = 0;
		if (dIntensityOfMutation < 0.2 && dIntensityOfMutation != 0){
			num_reinsertions  = 1;
		}
		else if (dIntensityOfMutation < 0.4 && dIntensityOfMutation >= 0.2){
			num_reinsertions  = 2;
		}
		else if (dIntensityOfMutation < 0.6 && dIntensityOfMutation >= 0.4){
			num_reinsertions  = 3;
		}
		else if (dIntensityOfMutation < 0.8 && dIntensityOfMutation >= 0.6){
			num_reinsertions  = 4;
		}
		else if (dIntensityOfMutation <= 1.0 && dIntensityOfMutation >= 0.8){
			num_reinsertions  = 5;
		}
		int[] solution = oSolution.getSolutionRepresentation().getSolutionRepresentation();
		ArrayList<Integer> solution_temp = new ArrayList<>(solution.length-1);
		int random_start;
		int random_finish;
		for(int i = 0; i < num_reinsertions; i++){
			solution_temp.clear();
			for (int j = 0; j < solution.length; j++){
				solution_temp.add(j,solution[j]);
			}
			random_start = m_oRandom.nextInt(solution.length);
			random_finish = random_start;
			while (random_finish == random_start) {
				random_finish = m_oRandom.nextInt(solution.length);
			}
			int removed_start = solution_temp.get(random_start);

			solution_temp.remove(random_start);

			if(random_start < random_finish) {
				random_finish--;
			}

			solution_temp.add(random_finish, removed_start);
			for (int j = 0; j < solution.length;j++){
				solution[j] = solution_temp.get(j);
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
