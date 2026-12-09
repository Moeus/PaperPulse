package com.paperpulse.modules.feed.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ArxivRssParserTest {
  private final ArxivRssParser parser = new ArxivRssParser();

  @Test
  void parsesAndNormalizesVersionedArxivEntry() throws Exception {
    String xml =
        """
        <rss xmlns:dc="http://purl.org/dc/elements/1.1/"><channel><item>
        <title> A useful paper </title><link>https://arxiv.org/abs/2512.12345v2</link>
        <description><![CDATA[<p>Research abstract.</p>]]></description>
        <dc:creator>Ada Lovelace, Alan Turing</dc:creator>
        <pubDate>Tue, 09 Dec 2025 10:00:00 GMT</pubDate>
        </item></channel></rss>
        """;
    var papers =
        parser.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)), "cs.AI");
    assertEquals(1, papers.size());
    assertEquals("2512.12345", papers.getFirst().arxivId);
    assertEquals("Research abstract.", papers.getFirst().abstractText);
    assertEquals("https://arxiv.org/pdf/2512.12345", papers.getFirst().pdfUrl);
    assertEquals(2, papers.getFirst().authors.size());
  }

  @Test
  void rejectsExternalEntities() {
    String xml =
        "<!DOCTYPE rss [<!ENTITY xxe SYSTEM"
            + " \"file:///etc/passwd\">]><rss><channel><item><title>&xxe;</title></item></channel></rss>";
    assertThrows(
        Exception.class,
        () ->
            parser.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)), "cs.AI"));
  }
}
