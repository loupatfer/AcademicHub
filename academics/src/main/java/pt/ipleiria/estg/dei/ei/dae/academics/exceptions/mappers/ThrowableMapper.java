package pt.ipleiria.estg.dei.ei.dae.academics.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.logging.Logger;

public class ThrowableMapper implements ExceptionMapper<Throwable> {
    private static final Logger logger =
            Logger.getLogger(Throwable.class.getCanonicalName());
    @Override
    public Response toResponse(Throwable e) {
        String errorMsg = e.getMessage();
        logger.warning("ERROR: " + errorMsg);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorMsg)
                .build();
    }
}
