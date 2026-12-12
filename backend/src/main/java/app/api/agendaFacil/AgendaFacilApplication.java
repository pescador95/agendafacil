package app.api.agendaFacil;


import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

import java.io.IOException;

import static app.core.helpers.utils.Info.logProjectInfo;

@QuarkusMain
public class AgendaFacilApplication {

    public static void main(String... args) throws IOException {
        Quarkus.run(args);
        logProjectInfo(false);
    }
}