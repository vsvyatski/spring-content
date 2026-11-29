package internal.org.springframework.content.rest.it.sqlserver;

import internal.org.springframework.content.rest.it.AbstractRestIT;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.RANDOM_PORT)
public class SqlServerRestIT extends AbstractRestIT {
}
