package use_case.generateboard;

import use_case.boardstate.BoardSnapshot;

/** The newly generated board, ready to be drawn. */
public record GenerateBoardOutputData(BoardSnapshot board) {}
