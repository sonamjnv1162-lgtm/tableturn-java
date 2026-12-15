package com.tableturn.table;

import com.tableturn.error.NoSuchBranch;
import com.tableturn.error.NoSuchTable;
import com.tableturn.table.TableRepository.Row;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TableService {

    private final BranchRepository branches;
    private final TableRepository tables;

    public TableService(BranchRepository branches, TableRepository tables) {
        this.branches = branches;
        this.tables = tables;
    }

    private List<Row> rows(String branch) {
        long branchId = branches.idOf(branch).orElseThrow(() -> new NoSuchBranch(branch));
        return tables.all(branchId);
    }

    // Step 13.1: the floor, filtered, and the count of free tables
    public FloorView floor(String branch, Section section, TableState state) {
        List<TableView> shown = rows(branch).stream()
                .map(this::toView)
                .filter(t -> section == null || t.section() == section)
                .filter(t -> state == null || t.state() == state)
                .toList();

        int free = (int) shown.stream()
                .filter(t -> t.state() == TableState.free)
                .count();

        return new FloorView(branch, free, shown);
    }

    // Step 13.2: one table
    public TableView table(String branch, String no) {
        return rows(branch).stream()
                .filter(r -> r.no().equals(no))
                .findFirst()
                .map(this::toView)
                .orElseThrow(() -> new NoSuchTable(branch, no));
    }

    // State is worked out from the current seating, never stored.
    private TableView toView(Row r) {
        TableState state = r.currentSeatingId() == null ? TableState.free : TableState.seated;
        return new TableView(r.no(), r.seats(), r.section(), state);
    }
}