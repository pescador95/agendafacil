package app.core.helpers.trace.monitor;

import app.core.application.config.entity.ApplicationConfig;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.common.jaxrs.ResponseImpl;

@Interceptor
@Monitor
public class MonitorInterceptor {

    private static final Logger LOGGER = Logger.getLogger(MonitorInterceptor.class);
    @Inject
    Contexto contexto;

    @AroundInvoke
    public Object logExecutionTime(InvocationContext context) throws Exception {
        long start = System.currentTimeMillis();

        ApplicationConfig applicationConfig = contexto.getApplicationConfigNew();

        Monitor annotation = context.getMethod().getAnnotation(Monitor.class);
        boolean logParams = annotation == null || annotation.logParams();
        boolean logResult = annotation == null || annotation.logResult();

        String methodName = context.getMethod().getDeclaringClass().getName() + "." + context.getMethod().getName();

        if (LOGGER.isDebugEnabled() && applicationConfig.getTraceMethods()) {
            LOGGER.debug("🔹 Executando: " + methodName);
            if (logParams) {
                LOGGER.debug("🔹 Parâmetros: " + java.util.Arrays.toString(context.getParameters()));
            }
        }

        try {
            Object result = context.proceed();
            long elapsedTime = System.currentTimeMillis() - start;

            if (LOGGER.isInfoEnabled() && applicationConfig.getTraceMethods()) {
                LOGGER.info("✅ " + methodName + " executado em " + elapsedTime + "ms");
                if (logResult) {

                    var resulting = (ResponseImpl) result;

                    if (BasicFunctions.isNotNull(resulting)) {

                        var statusInfo = resulting.getStatusInfo();
                        StringBuilder retorno = new StringBuilder("🔹 Retorno: ")
                                .append(statusInfo.getStatusCode())
                                .append(" - ")
                                .append(statusInfo.getReasonPhrase())
                                .append(" - ")
                                .append(statusInfo.getFamily());
                        LOGGER.info(retorno);
                    }
                }
            }

            return result;
        } catch (Exception e) {
            LOGGER.error("❌ Erro ao executar " + methodName, e);
            throw e;
        }
    }
}
