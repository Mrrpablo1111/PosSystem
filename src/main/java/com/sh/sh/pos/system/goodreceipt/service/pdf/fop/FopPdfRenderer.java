package com.sh.sh.pos.system.goodreceipt.service.pdf.fop;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.transform.sax.SAXResult;

import org.apache.fop.apps.Fop;
import org.apache.fop.apps.FopConfParser;
import org.apache.fop.apps.FopFactory;
import org.apache.fop.apps.MimeConstants;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class FopPdfRenderer {

    private final FopFactory fopFactory;

    public FopPdfRenderer() {
        try {
            this.fopFactory = createFopFactory();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to initialize Apache FOP", e
            );
        }
    }

    private FopFactory createFopFactory() throws Exception {

        Path fontDirectory =
                Files.createTempDirectory("sh-pos-fop-fonts-");

        Path regularFont = copyFont(
                "fonts/NotoSansKhmer-Regular.otf",
                fontDirectory.resolve("NotoSansKhmer-Regular.otf")
        );

        Path boldFont = copyFont(
                "fonts/NotoSansKhmer-Bold.otf",
                fontDirectory.resolve("NotoSansKhmer-Bold.otf")
        );

        String config = """
                <?xml version="1.0" encoding="UTF-8"?>
                <fop version="1.0">
                    <strict-configuration>true</strict-configuration>
                    <renderers>
                        <renderer mime="application/pdf">
                            <fonts>
                                <font kerning="yes"
                                      embed-url="%s"
                                      advanced="true">
                                    <font-triplet
                                        name="NotoSansKhmer"
                                        style="normal"
                                        weight="normal"/>
                                </font>

                                <font kerning="yes"
                                      embed-url="%s"
                                      advanced="true">
                                    <font-triplet
                                        name="NotoSansKhmer"
                                        style="normal"
                                        weight="bold"/>
                                </font>
                            </fonts>
                        </renderer>
                    </renderers>
                </fop>
                """.formatted(
                regularFont.toUri().toASCIIString(),
                boldFont.toUri().toASCIIString()
        );

        Path configFile = fontDirectory.resolve("fop.xconf");
        Files.writeString(configFile, config);

        FopConfParser parser =
                new FopConfParser(configFile.toFile());

        return parser.getFopFactoryBuilder().build();
    }

    private Path copyFont(
            String classpathLocation,
            Path destination
    ) throws IOException {

        ClassPathResource resource =
                new ClassPathResource(classpathLocation);

        if (!resource.exists()) {
            throw new IOException(
                    "Font not found in classpath: " + classpathLocation
            );
        }

        try (var inputStream = resource.getInputStream()) {
            Files.copy(inputStream, destination);
        }

        return destination;
    }

    public byte[] render(String foContent) {

        if (foContent == null || foContent.isBlank()) {
            throw new IllegalArgumentException(
                    "XSL-FO content is required"
            );
        }

        try (ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Fop fop = fopFactory.newFop(
                    MimeConstants.MIME_PDF,
                    output
            );

            Transformer transformer =
                    TransformerFactory.newInstance().newTransformer();

            transformer.transform(
                    new StreamSource(new StringReader(foContent)),
                    new SAXResult(fop.getDefaultHandler())
            );

            byte[] result = output.toByteArray();

            if (result.length == 0) {
                throw new IllegalStateException(
                        "Apache FOP generated an empty PDF"
                );
            }

            return result;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to render PDF using Apache FOP", e
            );
        }
    }
}
