package hu.blackbelt.judo.jsl.fullstack.karaf.project.test;

/*-
 * #%L
 * JUDO JSL Fullstack Karaf Project Template Test
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** XPath over generated poms, parsed without namespaces so plain element paths work. */
final class Poms {

    private Poms() {
    }

    static Document parse(Path pom) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            return factory.newDocumentBuilder().parse(pom.toFile());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot parse " + pom, e);
        }
    }

    static List<Node> nodes(Node context, String xpath) {
        try {
            NodeList list = (NodeList) XPathFactory.newInstance().newXPath().evaluate(xpath, context, XPathConstants.NODESET);
            List<Node> result = new ArrayList<>();
            for (int i = 0; i < list.getLength(); i++) {
                result.add(list.item(i));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException(xpath, e);
        }
    }

    static List<String> texts(Node context, String xpath) {
        List<String> result = new ArrayList<>();
        for (Node n : nodes(context, xpath)) {
            result.add(n.getTextContent().trim());
        }
        return result;
    }

    static String text(Node context, String xpath) {
        List<String> texts = texts(context, xpath);
        return texts.isEmpty() ? null : texts.get(0);
    }

    /** Direct children of {@code <properties>} as a map. */
    static Map<String, String> properties(Node propertiesElement) {
        Map<String, String> result = new LinkedHashMap<>();
        if (propertiesElement == null) {
            return result;
        }
        NodeList children = propertiesElement.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                result.put(child.getNodeName(), child.getTextContent().trim());
            }
        }
        return result;
    }

    /** The {@code <profile>} element with the given id, or null. */
    static Node profile(Document pom, String id) {
        List<Node> profiles = nodes(pom, "/project/profiles/profile[id='" + id + "']");
        return profiles.isEmpty() ? null : profiles.get(0);
    }

    /** Plugins (anywhere) with the given artifactId. */
    static List<Node> plugins(Node context, String artifactId) {
        return nodes(context, ".//plugin[artifactId='" + artifactId + "']");
    }
}
