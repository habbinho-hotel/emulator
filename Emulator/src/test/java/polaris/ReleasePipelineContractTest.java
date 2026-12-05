package polaris;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ReleasePipelineContractTest {

    private static final Path RELEASE_WORKFLOW = Path.of("../.github/workflows/build-release.yml");

    @Test
    void releaseRequiresAnExplicitVersionTag() throws Exception {
        String workflow = Files.readString(RELEASE_WORKFLOW);
        String triggers = workflow.substring(workflow.indexOf("on:"), workflow.indexOf("permissions:"));

        assertTrue(triggers.contains("tags: ['v*']"));
        assertFalse(triggers.contains("branches:"));
        assertFalse(triggers.contains("workflow_run:"));
        assertTrue(workflow.contains("GITHUB_REF_NAME"));
        assertTrue(workflow.contains("Expected tag v%s, got %s"));
    }

    @Test
    void releaseBuildRunsTheCompleteVerificationLifecycle() throws Exception {
        String workflow = Files.readString(RELEASE_WORKFLOW);

        assertTrue(workflow.matches("(?s).*run: (?:mvn|\\./mvnw) -B (?:-ntp )?clean verify.*"));
        assertFalse(workflow.contains("-DskipTests"));
    }

    @Test
    void shadedJarKeepsMultiReleaseClasses() throws Exception {
        String pom = Files.readString(Path.of("pom.xml"));
        String shade = pom.substring(pom.indexOf("<artifactId>maven-shade-plugin</artifactId>"));
        String manifest =
                shade.substring(shade.indexOf("ManifestResourceTransformer"), shade.indexOf("</manifestEntries>"));

        // Hibernate Validator 9.2+ (hibernate-accessor) keeps its Java 24+ classes under META-INF/versions; without
        // this
        // entry the merged jar falls back to classes that need a missing backport library and RCON validation crashes.
        assertTrue(manifest.contains("<Multi-Release>true</Multi-Release>"));
    }

    @Test
    void releaseArtifactsIncludeIntegrityMetadata() throws Exception {
        String workflow = Files.readString(RELEASE_WORKFLOW);
        String pom = Files.readString(Path.of("pom.xml"));

        assertTrue(pom.contains("<artifactId>cyclonedx-maven-plugin</artifactId>"));
        assertTrue(workflow.contains("actions/attest@"));
        assertTrue(workflow.contains("sbom-path:"));
        assertTrue(workflow.contains("attestations: write"));
        assertTrue(workflow.contains("id-token: write"));
        assertTrue(workflow.contains("-sbom.json"));
        assertTrue(workflow.contains("-jar-with-dependencies.jar.sha256"));
    }
}
