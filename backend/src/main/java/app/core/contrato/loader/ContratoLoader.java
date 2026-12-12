package app.core.contrato.loader;

import app.core.application.QueryFilter;
import app.core.contrato.entity.Contrato;
import app.core.contrato.entity.TipoContrato;
import app.core.contrato.repository.ContratoRepository;
import app.core.helpers.utils.BasicFunctions;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ContratoLoader {

    final ContratoLoader contratoLoader;
    final ContratoRepository contratoRepository;

    public ContratoLoader(ContratoLoader contratoLoader, ContratoRepository contratoRepository) {
        this.contratoLoader = contratoLoader;
        this.contratoRepository = contratoRepository;
    }

    public static TipoContrato getTipoContratoByUsuarioOrganizacaoDefault(String tenant) {

        TipoContrato tipoContrato = null;

        Contrato contrato = ContratoRepository.findByOrganizacao(tenant);

        if (BasicFunctions.isNotEmpty(contrato)) {
            tipoContrato = contrato.getTipoContrato();
        }
        return tipoContrato;
    }

    public static Contrato loadByOrganizacaoTenant(String tenant) {
        if (BasicFunctions.isNotEmpty(tenant)) {
            return ContratoRepository.findByOrganizacao(tenant);
        }
        return null;
    }

    public List<Contrato> list(QueryFilter queryFilter) {
        return contratoRepository.list(queryFilter);
    }

    public Integer count(QueryFilter queryFilter) {
        return contratoRepository.count(queryFilter);
    }

    public Optional<Contrato> loadLast() {
        return contratoRepository.findLast(Contrato.class, "ID");
    }
}