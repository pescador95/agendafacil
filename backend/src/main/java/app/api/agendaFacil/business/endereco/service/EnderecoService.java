package app.api.agendaFacil.business.endereco.service;

import app.api.agendaFacil.business.endereco.DTO.EnderecoDTO;
import app.api.agendaFacil.business.endereco.entity.Endereco;
import app.api.agendaFacil.business.endereco.filter.EnderecoFilters;
import app.api.agendaFacil.business.endereco.loader.EnderecoLoader;
import app.api.agendaFacil.business.endereco.manager.EnderecoManager;
import app.api.agendaFacil.business.endereco.repository.EnderecoRepository;
import app.api.agendaFacil.business.endereco.validator.EnderecoValidator;
import app.core.application.DTO.Responses;
import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static app.api.agendaFacil.business.endereco.filter.EnderecoFilters.makeEnderecoQueryStringByFilters;

@RequestScoped
public class EnderecoService extends EnderecoManager {

    private Endereco endereco = new Endereco();

    public EnderecoService() {
        super();
    }

    @Inject
    public EnderecoService(TokenExtractor context, EnderecoRepository enderecoRepository, EnderecoValidator enderecoValidator, EnderecoLoader enderecoLoader) {
        super(context, enderecoRepository, enderecoValidator, enderecoLoader);
    }

    public static List<EnderecoDTO> toDTO(List<Endereco> listaEndereco) {

        List<EnderecoDTO> listDTOS = new ArrayList<>();

        listaEndereco.forEach(endereco -> {

            EnderecoDTO enderecoDTO = new EnderecoDTO(endereco);

            listDTOS.add(enderecoDTO);
        });
        return listDTOS;
    }

    public static String makeEnderecoString(Endereco endereco) {

        if (BasicFunctions.isNotEmpty(endereco)) {
            StringBuilder enderecoFormatado = new StringBuilder();

            if (BasicFunctions.isNotEmpty(endereco.getLogradouro())) {
                enderecoFormatado.append(endereco.getLogradouro()).append(", ");
            }

            if (BasicFunctions.isNotEmpty(endereco.getNumero())) {
                enderecoFormatado.append(endereco.getNumero()).append(". ");
            }

            if (BasicFunctions.isNotEmpty(endereco.getCidade())) {
                enderecoFormatado.append(endereco.getCidade()).append(" - ");
            }

            if (BasicFunctions.isNotEmpty(endereco.getEstado())) {
                enderecoFormatado.append(endereco.getEstado());
            }

            return enderecoFormatado.toString();

        }
        return "Endereço não disponível";
    }

    public Response addEndereco(@NotNull EnderecoDTO pEnderecoDTO) {

        responses = new Responses();


        Endereco pEndereco = new Endereco(pEnderecoDTO);

        loadEnderecoById(pEndereco);

        if (BasicFunctions.isEmpty(endereco)) {

            endereco = new Endereco(context);

            validaEndereco(pEndereco);

        }

        if (!responses.hasMessages()) {

            endereco = new Endereco(pEndereco, context);

            enderecoRepository.create(endereco);

            responses.setStatus(201);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response updateEndereco(@NotNull EnderecoDTO pEnderecoDTO) throws BadRequestException {

        responses = new Responses();


        Endereco pEndereco = new Endereco(pEnderecoDTO);

        loadEnderecoById(pEndereco);

        if (BasicFunctions.isNotEmpty(endereco)) {
            validaEndereco(pEndereco);
        }
        if (!responses.hasMessages()) {
            endereco = endereco.endereco(endereco, pEndereco, context);

            enderecoRepository.update(endereco);

            responses.setStatus(200);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response deleteEndereco(@NotNull List<Long> pListaIdEndereco) {

        responses = new Responses();


        QueryFilter query = EnderecoFilters.updateField(pListaIdEndereco, Boolean.FALSE);

        enderecoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response reactivateEndereco(@NotNull List<Long> pListaIdEndereco) {

        responses = new Responses();


        QueryFilter query = EnderecoFilters.updateField(pListaIdEndereco, Boolean.TRUE);

        enderecoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    private void validaEndereco(Endereco pEndereco) {

        if (!enderecoValidator.validaEndereco(pEndereco)) {
            responses.setMessages("Não foi possível localizar o Endereço.");
            responses.setStatus(400);
        }
    }

    private void loadEnderecoById(Endereco pEndereco) {

        endereco = enderecoLoader.loadEnderecoById(pEndereco);
    }

    public Response findById(Long pId) {

        responses = new Responses();
        endereco = enderecoLoader.findById(pId);
        return Response.ok(new EnderecoDTO(endereco)).status(responses.getStatus()).build();
    }

    public Response count(String cep, String logradouro, Long numero, String complemento, String cidade, String estado, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        responses = new Responses();

        QueryFilter queryString = makeEnderecoQueryStringByFilters(cep, logradouro, numero, complemento, cidade, estado, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        Integer count = enderecoLoader.count(queryString);

        return Response.ok(count).status(responses.getStatus()).build();
    }

    public Response list(String cep, String logradouro, Long numero, String complemento, String cidade, String estado, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        responses = new Responses();

        QueryFilter queryString = makeEnderecoQueryStringByFilters(cep, logradouro, numero, complemento, cidade, estado, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        List<Endereco> endereco = enderecoLoader.list(queryString);

        return Response.ok(toDTO(endereco)).status(responses.getStatus()).build();
    }

    private void validaEnderecos(List<Endereco> enderecos) {


        if (BasicFunctions.isEmpty(enderecos)) {
            responses.setMessages("Pessoas não localizadas ou já excuídas.");
            responses.setStatus(404);
        }
    }

    private void validaEnderecosReativar(List<Endereco> enderecos) {
        if (enderecos.isEmpty()) {

            responses.setMessages("Pessoas não localizadas ou já reativadas.");
            responses.setStatus(404);
        }
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Endereco> entity = enderecoLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }
}
