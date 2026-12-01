package internal.org.springframework.content.jpa.io;

import org.springframework.content.jpa.io.AbstractBlobResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * JDBC blob resource for MariaDB.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public class MariaDbBlobResource extends AbstractBlobResource {

    public MariaDbBlobResource(Object id, JdbcTemplate template, PlatformTransactionManager txnMgr) {
        super(id, template, txnMgr);
    }
}
