package com.aim.project.obr.hyperheuristics;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import java.util.Arrays;

//AS = Adaptive Selection
public class AS_HH extends HyperHeuristic {

    public AS_HH(long lSeed) {
        super(lSeed);
    }

    @Override
    protected void solve(ProblemDomain oProblem) {

        int memory_size = 3;
        final int current_sol = 0;
        final int candidate_sol = 1;
        final int best_sol = 2;
        oProblem.setMemorySize(memory_size);
        oProblem.initialiseSolution(current_sol);
        oProblem.copySolution(current_sol, best_sol);
        double current_val = oProblem.getFunctionValue(current_sol);
        double best_value = current_val;
        int num_heuristics = oProblem.getNumberOfHeuristics();
        double[] heur_scores = new double[num_heuristics];
        Arrays.fill(heur_scores, 1.0);
        boolean[] is_cross = new boolean[num_heuristics];
        oProblem.solutionToString(0);
        for(int i : oProblem.getHeuristicsOfType(
                ProblemDomain.HeuristicType.CROSSOVER)) {is_cross[i] = true;}
        while(!hasTimeExpired()) {
            int sol_heuristic = selectHeuristic(heur_scores);
            double candidate_val;
            if(is_cross[sol_heuristic]) {

                candidate_val = oProblem.applyHeuristic(sol_heuristic, current_sol, best_sol, candidate_sol);

            } else {

                candidate_val = oProblem.applyHeuristic(sol_heuristic, current_sol, candidate_sol);
            }
            if(candidate_val < current_val) {
                heur_scores[sol_heuristic] += 2.0;
                current_val = candidate_val;
                oProblem.copySolution(candidate_sol, current_sol);
                if(candidate_val < best_value) {
                    best_value = candidate_val;
                    oProblem.copySolution(candidate_sol, best_sol);
                }
            } else if(candidate_val == current_val) {
                heur_scores[sol_heuristic] += 0.2;

            } else {
                heur_scores[sol_heuristic] *= 0.95;
            }
            if(heur_scores[sol_heuristic] < 0.1) {
                heur_scores[sol_heuristic] = 0.1;
            }
        }

    }
    private int selectHeuristic(double[] scores) {
        if(rng.nextDouble() < 0.1) {
            return rng.nextInt(scores.length);
        }
        double total = 0;
        for(double s : scores) {
            total += s;
        }
        double r = rng.nextDouble() * total;
        double cumulative = 0;
        for(int i = 0; i < scores.length; i++) {
            cumulative += scores[i];
            if(cumulative >= r) {
                return i;
            }
        }
        return scores.length - 1;

    }
    @Override
    public String toString() {

        return "AdaptiveSelectionHH";
    }
}