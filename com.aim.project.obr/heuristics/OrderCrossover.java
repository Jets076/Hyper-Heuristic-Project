package com.aim.project.obr.heuristics;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import com.aim.project.obr.interfaces.CrossoverHeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.solution.OBRSolution;

/**
 * This crossover type heuristic should take two parent solutions and create a single child
 * (chosen randomly) according to the explanation of OX from the lectures (see lecture 6).
 * When selecting the two cut points, you should ensure that it is not possible that all
 * sightseeing locations are within the segment to be copied. There is no requirement to
 * use either of the intensity of mutation or depth of search settings for this
 * implementation.
 *
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OrderCrossover implements CrossoverHeuristicInterface {
	
	private final Random m_oRandom;
	
	private ObjectiveFunctionInterface m_oObjectiveFunction;

	public OrderCrossover(Random oRandom) {
		
		this.m_oRandom = oRandom;
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
		OBRSolutionInterface p2 = oSolution.clone();
		int[] sol_rep = p2.getSolutionRepresentation().getSolutionRepresentation();

		for(int i = 0; i < sol_rep.length; i++) {
			int j = m_oRandom.nextInt(sol_rep.length);
			int temp = sol_rep[i];
			sol_rep[i] = sol_rep[j];
			sol_rep[j] = temp;
		}

		p2.getSolutionRepresentation().setSolutionRepresentation(sol_rep);
		return apply(oSolution, p2, oSolution, dDepthOfSearch, dIntensityOfMutation);

	}

	@Override
	public int apply(OBRSolutionInterface oParent1, OBRSolutionInterface oParent2,
                        OBRSolutionInterface oChild, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
		int[] p1 = oParent1.getSolutionRepresentation().getSolutionRepresentation();
		int[] p2 = oParent2.getSolutionRepresentation().getSolutionRepresentation();
		int size = p1.length;
		int[] child = new int[size];
        Arrays.fill(child, -1);
		int cut1 = m_oRandom.nextInt(size);
		int cut2 = m_oRandom.nextInt(size);
		if(cut1 > cut2) {
			int temp = cut1;
			cut1 = cut2;
			cut2 = temp;
		}
		if(cut1 == 0 && cut2 == size - 1) {
			cut2 = size - 2;
		}
		Set<Integer> used = new HashSet<>();
		for(int i = cut1; i <= cut2; i++) {
			child[i] = p1[i];
			used.add(p1[i]);
		}
		int currentIndex = (cut2 + 1) % size;
		int p2Index = (cut2 + 1) % size;
		while(currentIndex != cut1) {
			int candidate = p2[p2Index];
			if(!used.contains(candidate)) {
				child[currentIndex] = candidate;
				used.add(candidate);
				currentIndex = (currentIndex + 1) % size;
			}
			p2Index = (p2Index + 1) % size;
		}
		oChild.getSolutionRepresentation().setSolutionRepresentation(child);
		int cost = m_oObjectiveFunction.getObjectiveFunctionValue(oChild.getSolutionRepresentation());
		oChild.setObjectiveFunctionValue(cost);
		return cost;
	}
	/*
	 * TODO update the methods below to return the correct boolean value.
	 */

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

	@Override
	public void setObjectiveFunction(ObjectiveFunctionInterface oObjectiveFunction) {
		
		this.m_oObjectiveFunction = oObjectiveFunction;
	}
}
