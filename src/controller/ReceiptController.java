package controller;

import view.ReceiptDialog;

import java.awt.print.PrinterException;

/** Connects ReceiptDialog (view) to printing. */
public class ReceiptController {

    public ReceiptController(ReceiptDialog view) {
        view.addPrintListener(e -> {
            try {
                view.print();
            } catch (PrinterException ex) {
                view.showError("Could not print: " + ex.getMessage());
            }
        });
    }
}