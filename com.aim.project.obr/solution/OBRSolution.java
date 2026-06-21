package com.aim.project.obr.solution;

import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRSolution implements OBRSolutionInterface {
	SolutionRepresentationInterface myoRepresentation;
	int myObjectiveFunctionValue;
	public OBRSolution(SolutionRepresentationInterface oRepresentation, int iObjectiveFunctionValue) {

        // TODO
		this.myObjectiveFunctionValue = iObjectiveFunctionValue;
		this.myoRepresentation = oRepresentation;
	}

	@Override
	public int getObjectiveFunctionValue() {

        // TODO
        return this.myObjectiveFunctionValue;
	}

	@Override
	public void setObjectiveFunctionValue(int iObjectiveFunctionValue) {

        // TODO

		this.myObjectiveFunctionValue = iObjectiveFunctionValue;
	}

	@Override
	public SolutionRepresentationInterface getSolutionRepresentation() {

        // TODO
        return this.myoRepresentation;
	}
	
	@Override
	public OBRSolutionInterface clone() {
		SolutionRepresentationInterface rep_clone = this.myoRepresentation.clone();


        // TODO
		return new OBRSolution(rep_clone, myObjectiveFunctionValue);
	}

	@Override
	public int getNumberOfLocations() {

        // TODO

        return myoRepresentation.getSolutionRepresentation().length;
	}
}
