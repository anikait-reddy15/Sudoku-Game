package com.sudokuai.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sudokuai.model.Board;
import com.sudokuai.model.Difficulty;
import com.sudokuai.solver.BacktrackingSolver;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PuzzleGeneratorTest {
    @Test
    void generatesSolvablePuzzleWithUniqueSolution() {
        PuzzleGenerator generator =
                new PuzzleGenerator(new UniquenessChecker(), new Random(123L));
        UniquenessChecker checker = new UniquenessChecker();

        Board puzzle = generator.generatePuzzle(Difficulty.MEDIUM);

        assertTrue(checker.hasUniqueSolution(puzzle));
        assertEquals(1, checker.countSolutions(puzzle, 2));

        Optional<Board> solved = new BacktrackingSolver().solve(puzzle);
        assertTrue(solved.isPresent());
        assertTrue(solved.get().isCompleteAndValid());
    }

    @Test
    void generatedSolvedGridIsValidFullBoard() {
        PuzzleGenerator generator =
                new PuzzleGenerator(new UniquenessChecker(), new Random(99L));
        Board fullBoard = new Board(generator.generateSolvedGrid());

        assertTrue(fullBoard.isCompleteAndValid());
    }
}