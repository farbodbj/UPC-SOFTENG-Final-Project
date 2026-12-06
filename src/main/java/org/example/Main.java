package org.example;

import org.example.model.Cell.Cell;
import org.example.model.SpreadSheet.SpreadSheet;
import org.example.parser.Evaluator;
import org.example.parser.Parser;
import org.example.parser.Tokenizer;
import org.example.view.SpreadSheetEditor;

public class Main {
    public static void main(String[] args) {
        Tokenizer tokenizer = new Tokenizer();
        Parser parser = new Parser();
        Evaluator evaluator = new Evaluator(tokenizer, parser);

        Cell[][] cells = new Cell[0][0];
        SpreadSheet spsht = new SpreadSheet(evaluator, tokenizer, parser, cells);
        new SpreadSheetEditor(spsht).run();
    }
}