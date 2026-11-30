package ad.taller.odoo;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/**
 * Cliente XML-RPC mínimo sobre HttpClient, con parseo por DOM (fiable).
 * En clase el transporte sería la librería Apache XML-RPC; la API pública es equivalente.
 */
public final class XmlRpc {

    private final HttpClient http = HttpClient.newHttpClient();
    private final URI endpoint;

    public XmlRpc(String endpoint) { this.endpoint = URI.create(endpoint); }

    public Object call(String metodo, List<Object> params) throws IOException, InterruptedException {
        StringBuilder b = new StringBuilder("<?xml version=\"1.0\"?><methodCall><methodName>")
                .append(metodo).append("</methodName><params>");
        for (Object p : params) b.append("<param>").append(valor(p)).append("</param>");
        b.append("</params></methodCall>");
        HttpRequest req = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(10))
                .header("Content-Type", "text/xml")
                .POST(HttpRequest.BodyPublishers.ofString(b.toString(), java.nio.charset.StandardCharsets.UTF_8)).build();
        String resp = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
        return parse(resp);
    }

    // ---- serialización ----
    @SuppressWarnings("unchecked")
    static String valor(Object o) {
        if (o instanceof Integer i) return "<value><int>" + i + "</int></value>";
        if (o instanceof Boolean bo) return "<value><boolean>" + (bo ? 1 : 0) + "</boolean></value>";
        if (o instanceof String s) return "<value><string>" + esc(s) + "</string></value>";
        if (o instanceof List<?> l) {
            StringBuilder b = new StringBuilder("<value><array><data>");
            for (Object e : l) b.append(valor(e));
            return b.append("</data></array></value>").toString();
        }
        if (o instanceof Map<?, ?> m) {
            StringBuilder b = new StringBuilder("<value><struct>");
            for (var e : ((Map<String, Object>) m).entrySet())
                b.append("<member><name>").append(esc(e.getKey())).append("</name>")
                 .append(valor(e.getValue())).append("</member>");
            return b.append("</struct></value>").toString();
        }
        throw new IllegalArgumentException("tipo no soportado: " + o);
    }

    static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }

    // ---- parseo con DOM ----
    static Object parse(String xml) {
        try {
            var f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document doc = f.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));
            NodeList fault = doc.getElementsByTagName("fault");
            if (fault.getLength() > 0)
                throw new RuntimeException("Fallo XML-RPC: " + xml);
            Element param = (Element) doc.getElementsByTagName("param").item(0);
            return valorDe(primerHijo(param, "value"));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Respuesta XML-RPC no válida", e);
        }
    }

    static Object valorDe(Element value) {
        Element tipo = primerElemento(value);
        if (tipo == null) return value.getTextContent();       // <value>texto</value>
        String n = tipo.getTagName();
        switch (n) {
            case "int": case "i4": return Integer.parseInt(tipo.getTextContent().trim());
            case "boolean": return tipo.getTextContent().trim().equals("1");
            case "double": return Double.parseDouble(tipo.getTextContent().trim());
            case "string": return tipo.getTextContent();
            case "array": {
                List<Object> lista = new ArrayList<>();
                Element data = primerHijo(tipo, "data");
                for (Element v : hijos(data, "value")) lista.add(valorDe(v));
                return lista;
            }
            case "struct": {
                Map<String, Object> m = new LinkedHashMap<>();
                for (Element mem : hijos(tipo, "member"))
                    m.put(primerHijo(mem, "name").getTextContent(), valorDe(primerHijo(mem, "value")));
                return m;
            }
            default: return tipo.getTextContent();
        }
    }

    // ---- utilidades DOM ----
    static Element primerElemento(Element p) {
        for (Node n = p.getFirstChild(); n != null; n = n.getNextSibling())
            if (n.getNodeType() == Node.ELEMENT_NODE) return (Element) n;
        return null;
    }
    static Element primerHijo(Element p, String tag) {
        for (Element e : hijos(p, tag)) return e;
        return null;
    }
    static List<Element> hijos(Element p, String tag) {
        List<Element> out = new ArrayList<>();
        if (p == null) return out;
        for (Node n = p.getFirstChild(); n != null; n = n.getNextSibling())
            if (n.getNodeType() == Node.ELEMENT_NODE && ((Element) n).getTagName().equals(tag))
                out.add((Element) n);
        return out;
    }
}
