package com.aim.project.obr.runners;


import AbstractClasses.HyperHeuristic;
import com.aim.project.obr.hyperheuristics.AS_HH;

/**
 * its just copied from the SR_IE_VisualRunner
 */
public class AS_VisualRunner extends HH_Runner_Visual {

	public AS_VisualRunner(int instanceId) {

		super(instanceId);
	}

	@Override
	protected HyperHeuristic getHyperHeuristic(long lSeed) {

		return new AS_HH(lSeed);
	}
	
	public static void main(String [] args) {
        int iInstanceId = 8;
		HH_Runner_Visual runner = new AS_VisualRunner(iInstanceId);

		runner.run();
	}

}
