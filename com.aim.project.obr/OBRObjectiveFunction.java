package com.aim.project.obr;

import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.SolutionRepresentationInterface;
import com.aim.project.obr.instance.Location;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRObjectiveFunction implements ObjectiveFunctionInterface {

    private final OBRInstanceInterface m_oInstance;

	public OBRObjectiveFunction(OBRInstanceInterface oInstance) {

        this.m_oInstance = oInstance;
	}

	@Override
	public int getObjectiveFunctionValue(SolutionRepresentationInterface oSolution) {

        // TODO
//		int[] perms = oSolution.getSolutionRepresentation();
//		int funct_val = 0;
//		funct_val = funct_val + getDistanceBetweenBusDepotAndPoI(perms[0]);
//		for(int i = 0; i < perms.length - 1; i++) {
//			funct_val += getCost(perms[i], perms[i + 1]);
//		}
//		funct_val = funct_val + getDistanceBetweenBusDepotAndPoI(perms[perms.length - 1]);
//		return funct_val;
		int[] perms = oSolution.getSolutionRepresentation();

		long total_val = 0;
		total_val += getDistanceBetweenBusDepotAndPoI(perms[0]);
		for(int i = 0; i < perms.length - 1; i++) {

			total_val += getCost(perms[i], perms[i + 1]);
		}
		total_val += getDistanceBetweenBusDepotAndPoI(perms[perms.length - 1]);
		if(total_val > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		return (int) total_val;
	}

	@Override
	public int getCost(int iLocationA, int iLocationB) {
        // TODO
		Location a1 = m_oInstance.getLocationForPoI(iLocationA);
		Location a2 = m_oInstance.getLocationForPoI(iLocationB);
		long mx = a1.x() - a2.x();
		long my = a1.y() - a2.y();


		double result = Math.ceil(Math.sqrt((mx * mx)  + (my * my)));
        return (int) result;
	}

	@Override
	public int getDistanceBetweenBusDepotAndPoI(int iLocation) {

        // TODO
		Location poi = m_oInstance.getLocationForPoI(iLocation);
		Location bus = m_oInstance.getLocationOfBusDepot();

		double mx = poi.x() - bus.x();
		double my = poi.y() - bus.y();

		double result = Math.ceil(Math.sqrt(mx * mx)  + (my * my));
		return (int) result;
	}
}
