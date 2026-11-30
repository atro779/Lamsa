package com.lamsa.mobile.agent

import com.lamsa.mobile.coding.ArtifactManager
import com.lamsa.mobile.coding.GitEngine
import com.lamsa.mobile.coding.SandboxTerminal
import com.lamsa.mobile.coding.TaskQueueManager
import com.lamsa.mobile.coding.WorkspaceManager
import com.lamsa.mobile.screen.ScreenSnapshot
import com.lamsa.mobile.model.InputItem
import com.lamsa.mobile.security.NetworkAllowlist
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CodingModuleTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun codingToolsAreRegisteredWhenCodingAccessProvided() = runBlocking {
        val ws = WorkspaceManager(tmp.newFolder("ws"))
        val term = SandboxTerminal()
        val git = GitEngine(term, NetworkAllowlist())
        val queue = TaskQueueManager(tmp.newFile("q.json"))
        val artifacts = ArtifactManager(tmp.newFolder("art"), ws)
        val access = CodingAccess(ws, term, git, queue, artifacts)

        val exec = ToolExecutor(
            FakeDeviceController(listOf(ScreenSnapshot("com.lamsa.mobile", 1080, 2400, emptyList()))),
            FakeUserGate(),
            coding = access,
        )
        val names = exec.specs.map { it.name }
        assertTrue("workspace_projects" in names)
        assertTrue("terminal_run" in names)
        assertTrue("git_diff" in names)
        assertTrue("artifact_build_zip" in names)

        val createRes = exec.execute(
            InputItem.FunctionCall(
                "test-create-project",
                "workspace_create_project",
                buildJsonObject {
                    put("name", "hello-lamsa")
                    put("template", "kotlin")
                }.toString(),
            ),
            null,
        )
        assertTrue(createRes.output.contains("Created project 'hello-lamsa'"))
    }
}
