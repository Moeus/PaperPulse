package com.paperpulse.modules.feed.service;

import com.paperpulse.modules.paper.model.Paper;
import java.io.InputStream;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Component
public class ArxivRssParser {
  private static final Pattern ID =
      Pattern.compile(
          "(?:abs/|pdf/)([0-9]{4}\\.[0-9]{4,5}|[a-z-]+(?:\\.[A-Z]{2})?/\\d{7})(?:v\\d+)?");

  public List<Paper> parse(InputStream stream, String category) throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
    factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    factory.setXIncludeAware(false);
    var document = factory.newDocumentBuilder().parse(stream);
    NodeList items = document.getElementsByTagName("item");
    List<Paper> result = new ArrayList<>();
    for (int i = 0; i < items.getLength(); i++) {
      Element item = (Element) items.item(i);
      String link = text(item, "link");
      Matcher matcher = ID.matcher(link);
      if (!matcher.find()) continue;
      Paper p = new Paper();
      p.arxivId = matcher.group(1);
      p.title = text(item, "title").replaceAll("\\s+", " ").trim();
      p.abstractText =
          text(item, "description").replaceAll("(?s)<[^>]*>", " ").replaceAll("\\s+", " ").trim();
      p.authors = List.of(text(item, "dc:creator").split(",\\s*"));
      p.categories = List.of(category);
      String date = text(item, "pubDate");
      p.publishedAt =
          date.isBlank()
              ? Instant.now()
              : ZonedDateTime.parse(date, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
      p.updatedAt = p.publishedAt;
      p.arxivUrl = "https://arxiv.org/abs/" + p.arxivId;
      p.pdfUrl = "https://arxiv.org/pdf/" + p.arxivId;
      result.add(p);
    }
    return result;
  }

  private String text(Element element, String tag) {
    NodeList nodes = element.getElementsByTagName(tag);
    return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent().trim();
  }
}
