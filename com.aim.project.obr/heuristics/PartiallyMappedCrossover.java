package com.aim.project.obr.heuristics;

import java.util.Arrays;
import java.util.Random;

import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.CrossoverHeuristicInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class PartiallyMappedCrossover implements CrossoverHeuristicInterface {

	private final Random m_oRandom;

    private ObjectiveFunctionInterface m_oObjectiveFunction;

	public PartiallyMappedCrossover(Random oRandom) {
		
		this.m_oRandom = oRandom;
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
		OBRSolutionInterface solution = oSolution.clone();

		int[] sol_rep = solution.getSolutionRepresentation().getSolutionRepresentation();
		for(int i = 0; i < sol_rep.length; i++) {
			int j = m_oRandom.nextInt(sol_rep.length);
			int temp_val = sol_rep[i];
			sol_rep[i] = sol_rep[j];
			sol_rep[j] = temp_val;
		}
		solution.getSolutionRepresentation().setSolutionRepresentation(sol_rep);
		return apply(oSolution,solution,oSolution,dDepthOfSearch,dIntensityOfMutation);
	}

	@Override
	public int apply(OBRSolutionInterface oParent1, OBRSolutionInterface oParent2, OBRSolutionInterface oChild, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
		int[] p1 = oParent1.getSolutionRepresentation().getSolutionRepresentation();
		int[] p2 = oParent2.getSolutionRepresentation().getSolutionRepresentation();
		int par_lens = p1.length;
		int[] child = new int[par_lens];
        Arrays.fill(child, -1);
		int point1 = m_oRandom.nextInt(par_lens);
		int point2 = m_oRandom.nextInt(par_lens);
		if(point1 > point2) {
			int temp = point1;
			point1 = point2;
			point2 = temp;
		}
		if(point1 == 0 && point2 == par_lens - 1) {
			point2--;
		}
        if (point2 + 1 - point1 >= 0){
			System.arraycopy(p1, point1, child, point1, point2 + 1 - point1);
		}
		for(int i = point1; i <= point2; i++) {

			int value = p2[i];

			if(!has_val(child, value)) {

				int pos = i;

				while(true) {

					int mapped = p1[pos];

					pos = findIndex(p2, mapped);

					if(child[pos] == -1) {
						child[pos] = value;
						break;
					}
				}
			}
		}
		for(int i = 0; i < par_lens; i++) {

			if(child[i] == -1) {
				child[i] = p2[i];
			}
		}
		oChild.getSolutionRepresentation().setSolutionRepresentation(child);
		int max_val =
				m_oObjectiveFunction.getObjectiveFunctionValue(
						oChild.getSolutionRepresentation()
				);

		oChild.setObjectiveFunctionValue(max_val);

		return max_val;
	}

	@Override
	public void setObjectiveFunction(ObjectiveFunctionInterface oObjectiveFunction) {

        this.m_oObjectiveFunction = oObjectiveFunction;
	}

	@Override
	public boolean isCrossover() {

		// TODO
		return true;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		// TODO
		return false;
	}

	@Override
	public boolean usesDepthOfSearch() {

		// TODO
		return false;
	}
	public int apply_2(int lower, int higher,int[] lower_list, int[] higher_list, OBRSolutionInterface oSolution){
		int[] offspring1 = lower_list;
		int[] offspring2 = higher_list;
		int[] temp1 = new int[lower_list.length];
		int[] temp2 = new int[higher_list.length];
		for (int i = lower; i < higher; i++){
			temp1[i] = lower_list[i];
			temp2[i] = higher_list[i];
			offspring2[i] = lower_list[i];
			offspring1[i] = higher_list[i];

		}
		for (int i = 0; i < higher; i++){
			boolean overlap1 = false;
			boolean overlap2 = false;
			int index1 = 0;
			int index2 = 0;
			for (int j = lower; j < higher; j++) {
				if (offspring1[j] == lower_list[i]) {
					overlap1 = true;
					index1 = j;
				}
				if (offspring2[j] == higher_list[i]) {
					overlap2 = true;
					index2 = j;
				}
			}

			if(!overlap1){
				offspring1[i] = lower_list[i];
			}
			else{
				offspring1[i] = temp2[index1];
				}
			if(!overlap2){
				offspring2[i] = higher_list[i];
			}
			else{
				offspring2[i] = temp1[index2];
			}
		}

		if (m_oRandom.nextInt(10) % 2 == 0){
			oSolution.getSolutionRepresentation().setSolutionRepresentation(offspring1);
		}
		else{
			oSolution.getSolutionRepresentation().setSolutionRepresentation(offspring2);
		}
		return m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
	}
	public int apply_1(int lower, int higher, OBRSolutionInterface oSolution){
		return m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
	}
	private boolean has_val(int[] arr, int value) {
		for(int x : arr) {
			if(x == value) {
				return true;
			}
		}
		return false;
	}
	private int findIndex(int[] arr, int value) {
		for(int i = 0; i < arr.length; i++) {
			if(arr[i] == value) {
				return i;
			}
		}
		return -1;
	}
}
