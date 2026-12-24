package dao;

import domain.Conflict;
import java.util.List;

public class ConflictDAO {

    public List<Conflict> findOpenConflicts() {
        throw new UnsupportedOperationException("TODO (DB): ConflictDAO.findOpenConflicts");
    }

    public Conflict findConflict(String conflictId) {
        throw new UnsupportedOperationException("TODO (DB): ConflictDAO.findConflict");
    }

    public boolean persistFinalConflictResolution(Conflict conflict) {
        throw new UnsupportedOperationException("TODO (DB): ConflictDAO.persistFinalConflictResolution");
    }
}
