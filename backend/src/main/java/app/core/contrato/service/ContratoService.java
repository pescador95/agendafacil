package app.core.contrato.service;

import app.core.application.DTO.Responses;
import app.core.application.QueryFilter;
import app.core.contrato.DTO.ContratoDTO;
import app.core.contrato.entity.Contrato;
import app.core.contrato.entity.TipoContrato;
import app.core.contrato.filter.ContratoFilters;
import app.core.contrato.loader.ContratoLoader;
import app.core.contrato.manager.ContratoManager;
import app.core.contrato.repository.ContratoRepository;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static app.core.contrato.filter.ContratoFilters.makeContratoQueryStringByFilters;

@RequestScoped
@Transactional
public class ContratoService extends ContratoManager {

    private final List<ContratoDTO> contratosDTO = new ArrayList<>();
    private Contrato contrato = new Contrato();
    private TipoContrato tipoContrato = new TipoContrato();

    public ContratoService() {
        super();
    }

    @Inject
    public ContratoService(TokenExtractor context, ContratoLoader contratoLoader, ContratoRepository contratoRepository, RedisService redisService) {
        super(context, contratoLoader, contratoRepository, redisService);
    }

    public void create(Contrato contrato) {
        contratoRepository.create(contrato);
    }

    public void update(Contrato contrato) {
        contratoRepository.update(contrato);
    }


    public Response addContrato(@NotNull ContratoDTO pContrato) {


        responses = new Responses();


        if (BasicFunctions.isNotEmpty(pContrato, pContrato.getTenant())) {

            contrato = ContratoRepository.findByTenant(pContrato.getTenant());
        }

        validaContrato(pContrato);

        loadTipoContrato(pContrato);

        if (BasicFunctions.isEmpty(contrato)) {

            contrato = new Contrato(context, pContrato, tipoContrato);

            if (!responses.hasMessages()) {

                contrato.setAtivo(Boolean.TRUE);
                create(contrato);

                responses.setStatus(201);
            }
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response updateContrato(@NotNull ContratoDTO pContrato) {


        responses = new Responses();


        if (BasicFunctions.isValid(pContrato)) {
            contrato = ContratoRepository.findById(pContrato.getId());
        }
        validaContratoAtualizar(pContrato);

        loadTipoContrato(pContrato);

        if (!responses.hasMessages()) {

            contrato = contrato.contrato(contrato, pContrato, tipoContrato);

            update(contrato);

            responses.setStatus(200);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response deleteContrato(@NotNull List<Long> pListIdContrato) {

        responses = new Responses();


        QueryFilter query = ContratoFilters.updateField(pListIdContrato, Boolean.FALSE);

        contratoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response reactivateContrato(@NotNull List<Long> pListIdContrato) {

        responses = new Responses();


        QueryFilter query = ContratoFilters.updateField(pListIdContrato, Boolean.TRUE);

        contratoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response findById(Long pId) {

        responses = new Responses();

        contrato = ContratoRepository.findById(pId);

        return Response.ok(new ContratoDTO(contrato)).status(responses.getStatus()).build();
    }

    public Response count(String tenant, Long tipoContrato, Integer numeroMaximoSessoes, String consideracoes, LocalDate dataContrato, LocalDate dataTermino, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {


        responses = new Responses();

        QueryFilter queryString = makeContratoQueryStringByFilters(tenant, tipoContrato, numeroMaximoSessoes, consideracoes, dataContrato, dataTermino, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        responses = new Responses();

        Integer count = contratoLoader.count(queryString);

        return Response.ok(count).status(responses.getStatus()).build();
    }

    public Response list(String tenant, Long tipoContrato, Integer numeroMaximoSessoes, String consideracoes, LocalDate dataContrato, LocalDate dataTermino, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {


        QueryFilter queryString = makeContratoQueryStringByFilters(tenant, tipoContrato, numeroMaximoSessoes, consideracoes, dataContrato, dataTermino, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        responses = new Responses();

        List<Contrato> contratos = contratoLoader.list(queryString);

        return Response.ok(toDTO(contratos)).status(responses.getStatus()).build();
    }

    private void validaContrato(ContratoDTO pContrato) {

        if (BasicFunctions.isNotEmpty(contrato)) {
            responses.setData(contrato);
            responses.setMessages("Contrato já cadastrado!");
            responses.setStatus(400);
        }

        if (BasicFunctions.isNotEmpty(pContrato) && BasicFunctions.isInvalid(pContrato.getNumeroMaximoSessoes())) {

            responses.setData(contrato);
            responses.setMessages("Informe o número máximo de sessões!");
            responses.setStatus(400);

        }
    }

    private void validaContratoAtualizar(ContratoDTO pContrato) {
        if (BasicFunctions.isNotEmpty(pContrato) && (BasicFunctions.isEmpty(pContrato.getTenant()) || BasicFunctions.isEmpty(pContrato.getDataContrato())
                || (BasicFunctions.isEmpty(pContrato.getNumeroMaximoSessoes())))) {
            responses.setMessages("Informe os dados para atualizar o cadastro do Contrato.");
        }
    }

    private void validaContratos(List<Contrato> contratos) {

        if (BasicFunctions.isEmpty(contratos)) {

            responses.setMessages("Contratos não localizados ou já excluídos.");
            responses.setStatus(404);
        }
    }

    private void validaContratosReativar(List<Contrato> contratos) {

        if (BasicFunctions.isEmpty(contratos)) {

            responses.setMessages("Contratos não localizados ou já reativados.");
            responses.setStatus(404);
        }
    }

    private List<ContratoDTO> toDTO(List<Contrato> entityList) {

        List<ContratoDTO> entityDTOList = new ArrayList<>();

        if (BasicFunctions.isNotEmpty(entityList)) {
            entityList.forEach(entity -> {
                entityDTOList.add(new ContratoDTO(entity));
            });
        }
        return entityDTOList;
    }

    private void loadTipoContrato(ContratoDTO entityDTO) {
        if (BasicFunctions.isNotEmpty(entityDTO.getTipoContrato()) && BasicFunctions.isValid(entityDTO.getTipoContrato())) {
            tipoContrato = TipoContrato.findById(entityDTO.getTipoContrato());
        }
        if (BasicFunctions.isEmpty(tipoContrato)) {
            responses.setMessages("Tipo de Contrato não localizado.");
            responses.setStatus(400);
        }
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Contrato> entity = contratoLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }
}
