package app.api.agendaFacil.management.scheduler.service;

import app.api.agendaFacil.business.agendamento.repository.AgendamentoRepository;
import app.api.agendaFacil.business.lembrete.thread.LembreteThread;
import app.api.agendaFacil.management.scheduler.manager.SchedulerManager;
import app.core.application.tenant.TenantService;
import app.core.helpers.utils.HttpService;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static app.core.helpers.utils.Info.quarkusBaseURL;

@ApplicationScoped
public class SchedulerServices extends SchedulerManager {

    public SchedulerServices() {
        super();
    }

    @Inject
    public SchedulerServices(LembreteThread lembreteThread, TenantService tenantService, AgendamentoRepository agendamentoRepository) {
        super(lembreteThread, tenantService, agendamentoRepository);
    }

    @Scheduled(cron = "{counter.cron.expression45s}")
    public void run() throws IOException, InterruptedException {
        if (getSchedulerEnabled()) {
            execute(tenantService.getTenants());
        }
    }

    @ActivateRequestContext
    public void execute(List<String> tenants) throws IOException, InterruptedException {

        HttpService httpService = new HttpService();

        List<CompletableFuture<Void>> futures = tenants.stream().map(tenant -> {
            String url = quarkusBaseURL() + "/agendafacil/schedulerServices/execute";
            return CompletableFuture.runAsync(() -> httpService.post(url, String.valueOf(tenant)));
        }).toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    @Transactional
    public void verifyAndRunScheduler(String tenant) throws IOException, InterruptedException {

        this.setTenant(tenant);

        if (getSchedulerEnabled()) {

            lembreteThread.gerarLembretesAdicionarFila();

            if (canRunScheduler()) {
                runScheduler();
            }
        }
    }

    @Transactional
    public void runScheduler() throws IOException, InterruptedException {
        lembreteThread.filaLembreteAgendamentos();
    }

    public Boolean canRunScheduler() {
        return agendamentoRepository.canIRunScheduler();
    }
}