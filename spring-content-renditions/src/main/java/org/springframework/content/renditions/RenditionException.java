package org.springframework.content.renditions;

import org.springframework.core.NestedRuntimeException;

import java.io.Serial;

public class RenditionException extends NestedRuntimeException {
    @Serial
    private static final long serialVersionUID = -533517922389596572L;

    public RenditionException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
