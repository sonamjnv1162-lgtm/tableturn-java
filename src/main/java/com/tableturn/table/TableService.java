package com.tableturn.table;

import com.tableturn.error.NoSuchBranch;
import com.tableturn.error.NoSuchTable;
import com.tableturn.party.PartyIds;
import com.tableturn.table.TableRepository.Row;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TableService {

    private final BranchRepository branches;
    private final TableRepository tables;
    private final Clock clock;

    public TableService(BranchRepository branches, TableRepository tables, Clock clock) {
        this.branches = branches;
        this.tables = tables;
        this.clock = clock;
    }

    private List<Row> rows(String branch) {
        long branchId = branches.idOf(branch).orElseThrow(() -> new NoSuchBranch(branch));
        return tables.all(branchId);
    }

    // Step 13.1: the floor, filtered, and the count of free tables
    public FloorView floor(String branch, Section section, TableState state) {
        List<TableView> shown = rows(branch).stream()
                .map(this::view)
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
                .map(this::view)
                .orElseThrow(() -> new NoSuchTable(branch, no));
    }

    /**
     * Derived on every read: free when no seating is current; uncleared once its party has left; seated while the party
     * is still there, with the minutes it has sat counted from the clock.
     */
    private TableView view(TableRepository.Row row) {
        if (row.currentSeatingId() == null) {
            return new TableView(row.no(), row.seats(), row.section(), TableState.free, null, null);
        }
        if (row.leftAt() != null) {
            return new TableView(row.no(), row.seats(), row.section(), TableState.uncleared, null, null);
        }
        int seatedMinutes = (int) Duration.between(row.seatedAt(), clock.instant()).toMinutes();
        return new TableView(row.no(), row.seats(), row.section(), TableState.seated, PartyIds.format(row.partyId()),
                seatedMinutes);
    }
}