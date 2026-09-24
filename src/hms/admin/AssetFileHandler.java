/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

import hms.FileHandler;

/**
 *
 * @author litya
 */
public class AssetFileHandler extends FileHandler<AssetRequest> {

    public AssetFileHandler() {
        super("data/assets.txt");
    }

    @Override
    protected String toLine(AssetRequest obj) {
        return obj.toCsvLine();
    }

    @Override
    protected AssetRequest fromLine(String line) {
        return AssetRequest.fromCsvLine(line);
    }
}
