package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MetadataListTest {

    @Test
    fun metadataListRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            MetadataList(
                                count = 2,
                                title = "Owner",
                                modifier = Modifier.testTag("metadata"),
                            ) { index ->
                                MetadataListItem(label = "Label $index") {
                                    Text("Value $index")
                                }
                            }
                        }
                    }
                }
                onNodeWithTag("metadata").assertExists()
                onNodeWithText("Owner").assertExists()
                onNodeWithText("Label 0").assertExists()
                onNodeWithText("Value 1").assertExists()
            }
        }
    }

    @Test
    fun labelPositionsColumnsAndHorizontalOrientationRenderAllItems() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        MetadataList(
                            count = 4,
                            columns = 2,
                            labelWidth = 80.dp,
                        ) { index ->
                            MetadataListItem(label = "Grid $index") {
                                Text("Grid Value $index")
                            }
                        }
                        MetadataList(
                            count = 2,
                            orientation = MetadataListOrientation.Horizontal,
                        ) { index ->
                            MetadataListItem(
                                label = "Flow $index",
                                icon = { Text("icon") },
                            ) {
                                Text("Flow Value $index")
                            }
                        }
                        MetadataList(
                            count = 1,
                            labelPosition = MetadataListLabelPosition.Top,
                        ) { index ->
                            MetadataListItem(label = "Stacked $index") {
                                Text("Stacked Value $index")
                            }
                        }
                    }
                }
            }
            for (index in 0 until 4) {
                onNodeWithText("Grid $index").assertExists()
                onNodeWithText("Grid Value $index").assertExists()
            }
            onNodeWithText("Flow 1").assertExists()
            onNodeWithText("Flow Value 1").assertExists()
            onNodeWithText("Stacked 0").assertExists()
            onNodeWithText("Stacked Value 0").assertExists()
        }
    }

    @Test
    fun iconSlotRendersBesideLabel() {
        var iconComposed = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    MetadataList(count = 1) {
                        MetadataListItem(
                            label = "Created",
                            icon = {
                                iconComposed++
                                Text("icon-slot")
                            },
                        ) {
                            Text("Yesterday")
                        }
                    }
                }
            }
            onNodeWithText("icon-slot").assertExists()
            onNodeWithText("Created").assertExists()
            onNodeWithText("Yesterday").assertExists()
        }
        assertEquals(1, iconComposed)
    }

    @Test
    fun collapsibleMetadataListTogglesShowMoreAndLess() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    MetadataList(
                        count = 4,
                        title = "Attributes",
                        maxNumOfItems = 2,
                    ) { index ->
                        MetadataListItem(label = "Key $index") {
                            Text("Row Value $index")
                        }
                    }
                }
            }
            onNodeWithText("Row Value 0").assertExists()
            onNodeWithText("Row Value 1").assertExists()
            onNodeWithText("Row Value 2").assertDoesNotExist()
            onNodeWithText("Row Value 3").assertDoesNotExist()
            onNodeWithText("Show more").assertExists()

            onNodeWithText("Show more").performClick()
            waitForIdle()
            onNodeWithText("Row Value 2").assertExists()
            onNodeWithText("Row Value 3").assertExists()
            onNodeWithText("Show less").assertExists()

            onNodeWithText("Show less").performClick()
            waitForIdle()
            onNodeWithText("Row Value 2").assertDoesNotExist()
            onNodeWithText("Show more").assertExists()
        }
    }

    @Test
    fun noToggleWhenNotCollapsible() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    MetadataList(count = 2, maxNumOfItems = 2) { index ->
                        MetadataListItem(label = "Key $index") {
                            Text("Value $index")
                        }
                    }
                }
            }
            onNodeWithText("Show more").assertDoesNotExist()
            onNodeWithText("Value 1").assertExists()
        }
    }
}
