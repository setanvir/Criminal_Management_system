package com.crimemanagement.repository;

import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.model.CaseStatus;
import com.crimemanagement.model.CrimeType;
import com.crimemanagement.store.SerializationStore;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CaseFileManager extends ObjectFileManager<CaseRecord> {
    public CaseFileManager() {
        super("cases.dat");
        migrateLegacyFile();
    }

    private void migrateLegacyFile() {
        if (Files.exists(filePath)) return;
        List<CaseRecord> records = new ArrayList<CaseRecord>();
        if (Files.exists(filePath.resolveSibling("cases.ser"))) {
            List<com.crimemanagement.model.Case> legacy =
                    new SerializationStore<com.crimemanagement.model.Case>("cases.ser").load();
            for (com.crimemanagement.model.Case oldCase : legacy) {
                records.add(new CaseRecord(oldCase.getCaseId(), oldCase.getCrimeType(),
                        CrimeType.fromLabel(oldCase.getCrimeType()), oldCase.getDetails(),
                        oldCase.getLocation(), CaseStatus.fromLegacy(oldCase.getStatus()),
                        oldCase.getDateOfCrime(), null, ""));
            }
        }
        save(records);
    }
}
