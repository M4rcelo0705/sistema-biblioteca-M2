package sistemabiblioteca.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/** Utilitário para parâmetros opcionais de PreparedStatement. */
final class ParametrosSql {

    private ParametrosSql() {
    }

    /** Define uma data que pode ser nula, sem precisar de if/else. */
    static void definirData(
            PreparedStatement comando,
            int indice,
            LocalDate data) throws SQLException {

        if (data == null) {
            comando.setNull(indice, Types.DATE);
            return;
        }

        comando.setDate(indice, Date.valueOf(data));
    }
}
