package app.core.helpers.utils;

import app.core.application.QueryFilter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.jboss.logging.Logger;
import org.jetbrains.annotations.NotNull;

import javax.swing.text.MaskFormatter;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;


public class StringFunctions {

    private static final Logger LOGGER = Logger.getLogger(StringFunctions.class);

    public static String createToken(Integer length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        RandomGenerator random = RandomGenerator.getDefault();

        return random.ints(length, 0, chars.length())
                .mapToObj(chars::charAt)
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }

    public static String makeMaskCnpjFormatter(String pCnpj) throws ParseException {
        MaskFormatter mask;
        mask = new MaskFormatter("###.###.###/####-##");
        if (BasicFunctions.isNotEmpty(pCnpj)) {
            mask.setValueContainsLiteralCharacters(false);
            return mask.valueToString(pCnpj);
        }
        return null;
    }

    public static String removeChars(String pText) {
        if (BasicFunctions.isNotEmpty(pText)) {
            String text = pText.replaceAll("^\\[", "");
            return text.replaceAll("]", "");
        }
        return null;
    }

    public static List<String> removeCharsList(List<String> pText) {
        List<String> returnTexts = new ArrayList<>();

        if (BasicFunctions.isNotEmpty(pText)) {

            pText.forEach(text -> {
                String textReturn;
                textReturn = text.replaceAll("]", "");
                returnTexts.add(textReturn);
            });
            return returnTexts;
        }
        return null;
    }

    public static String makeOnlyNumbers(String text) {
        if (BasicFunctions.isNotEmpty(text)) {
            return text.replaceAll("[^0-9]+", "");
        }
        return null;
    }

    public static String makeMaskCelularFormatter(String celular) throws ParseException {

        MaskFormatter mask;
        mask = new MaskFormatter("(##) # ####-####");
        mask.setValueContainsLiteralCharacters(false);

        if (BasicFunctions.isNotEmpty(celular)) {
            return mask.valueToString(celular);
        }
        return null;
    }

    public static String dataFormatter(LocalDate pData) {
        if (BasicFunctions.isNotEmpty(pData)) {
            return pData.getDayOfMonth() + "/" + pData.getMonthValue() + "/" + pData.getYear();
        }
        return null;
    }

    public static String makeMensagemByNotificacaoTemplate(String mensagem, Map<String, String> substituicoes) {
        if (BasicFunctions.isNotEmpty(mensagem, substituicoes)) {
            for (Map.Entry<String, String> entrada : substituicoes.entrySet()) {
                if (BasicFunctions.isNotEmpty(entrada)) {
                    mensagem = mensagem.replace(entrada.getKey(), entrada.getValue());
                }

            }
            return mensagem;
        }
        return null;
    }


    public static String extractNumericDigits(String str) {

        if (BasicFunctions.isNotEmpty(str)) {
            return str.replaceAll("\\D+", "");
        }
        return null;
    }

    public static String getClassName(Object clazz) {

        if (BasicFunctions.isNotEmpty(clazz)) {
            if (clazz instanceof ArrayList<?>) {
                return ((ArrayList) clazz).get(0).getClass().getSimpleName();
            }
            return clazz.getClass().getSimpleName();
        }
        return "";
    }

    public static List<String> getMimeTypes() {
        return Arrays.asList("image/jpg", "image/jpeg", "application/msword",
                "application/vnd.ms-excel", "application/xml",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "image/gif",
                "image/png", "text/plain", "application/vnd.ms-powerpoint", "application/pdf", "text/csv",
                "document/doc", "document/docx",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/zip",
                "application/vnd.sealed.xls");
    }

    public static String mapToJson(Map<String, ?> attributes) {
        StringBuilder jsonBuilder = new StringBuilder("{");

        boolean firstEntry = true;

        for (Map.Entry<String, ?> entry : attributes.entrySet()) {
            if (!firstEntry) {
                jsonBuilder.append(", ");
            }
            firstEntry = false;

            appendKeyValue(jsonBuilder, entry.getKey(), entry.getValue());
        }

        jsonBuilder.append("}");
        return jsonBuilder.toString();
    }

    private static void appendKeyValue(StringBuilder jsonBuilder, String key, Object value) {
        jsonBuilder.append("\"").append(key).append("\":");
        jsonBuilder.append(formatValue(value));
    }

    private static String formatValue(Object value) {
        if (value instanceof String) {
            return "\"" + value + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        return "\"" + value.toString() + "\"";
    }

    public static String objectToJson(Object obj) {

        String jsonPayload = "";

        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
            jsonPayload = mapper.writeValueAsString(obj);
        } catch (Exception e) {
            LOGGER.error("Erro ao converter objeto para JSON: ", e);
        } finally {
            return jsonPayload;
        }
    }

    public static <T> String listObjectToJson(T... objs) {

        String jsonPayload = "";

        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
            return jsonPayload = mapper.writeValueAsString(objs);
        } catch (Exception e) {
            LOGGER.error("Erro ao converter objeto para JSON: ", e);
        } finally {
            return jsonPayload;
        }
    }

    public static String attributeToJson(String name, String value) {
        return "{\"" + name + "\":\"" + value + "\"}";
    }

    public static String dateFormat(@NotNull LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static StringBuilder count(String table, String alias, String target) {
        String select = "SELECT COUNT(alias.target) FROM table alias "
                .replace("table", table)
                .replace("target", target)
                .replace("alias", alias);
        return new StringBuilder(select);
    }

    public static StringBuilder select(String table, String alias) {
        String select = "SELECT alias.* FROM table alias "
                .replace("table", table)
                .replace("alias", alias);
        return new StringBuilder(select);
    }

    public static StringBuilder select(String table, String alias, String field) {
        String select = "SELECT alias.field FROM table alias "
                .replace("table", table)
                .replace("alias", alias)
                .replace("field", field);
        return new StringBuilder(select);
    }

    public static StringBuilder updateField(String table, String field, Boolean target) {
        String select = "UPDATE table SET field = target "
                .replace("table", table)
                .replace("field", field)
                .replace("target", target.toString());
        return new StringBuilder(select);
    }

    public static StringBuilder join() {
        return new StringBuilder();
    }

    public static StringBuilder where() {
        return new StringBuilder("WHERE 1 = 1 ");
    }

    public static StringBuilder where(Boolean ativo) {
        String where = "WHERE id in (:entityId) and ativo != bool"
                .replace("bool", ativo.toString());
        return new StringBuilder(where);
    }

    public static StringBuilder where(String alias, Boolean ativo) {
        String where = "WHERE alias.ativo = value "
                .replace("alias", alias)
                .replace("value", ativo.toString());
        return new StringBuilder(where);
    }

    public static StringBuilder groupBy(String alias, String value) {
        String groupBy = "group by alias.groupBy "
                .replace("alias", alias)
                .replace("groupBy", value);
        return new StringBuilder(groupBy).append(" ");
    }

    public static StringBuilder orderBy(String alias, String strgOrder, String sortQuery) {
        String groupBy = "order by alias.groupBy sortQuery "
                .replace("alias", alias)
                .replace("groupBy", strgOrder)
                .replace("sortQuery", sortQuery);
        return new StringBuilder(groupBy).append(" ");
    }

    public static StringBuilder paginate(Integer pageSize, Integer pageIndex) {
        String limit, offset;
        limit = String.valueOf(pageSize);
        offset = String.valueOf((Math.max(1, pageIndex) - 1) * pageSize);
        return new StringBuilder("limit ").append(limit).append(" OFFSET ").append(offset);
    }

    public static QueryFilter updateField(String table, String field, Boolean ativo, List<Long> ids) {

        StringBuilder sql;

        sql = StringFunctions.updateField(table, field, ativo).append(StringFunctions.where(ativo));

        Map<String, Object> params = new HashMap<>();

        params.put("entityId", ids);

        return new QueryFilter(params, sql, null);
    }

    public String makeMaskCpfFormatter(String pCpf) throws ParseException {

        MaskFormatter mask;
        mask = new MaskFormatter("###.###.###-##");
        if (BasicFunctions.isNotEmpty(pCpf)) {
            mask.setValueContainsLiteralCharacters(false);
            return mask.valueToString(pCpf);
        }
        return null;
    }

    public String makeMaskRgFormatter(String pRg) throws ParseException {

        MaskFormatter mask;
        mask = new MaskFormatter("##.###.###-#");
        if (BasicFunctions.isNotEmpty(pRg)) {
            mask.setValueContainsLiteralCharacters(false);
            return mask.valueToString(pRg);
        }
        return null;
    }
}