package io.c5s.astryx

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class ChatTest {

    @Test
    fun chatLayoutRendersEmptyStateAndComposer() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatLayout(
                        isEmpty = true,
                        emptyState = { Text("No messages yet", TextType.Body) },
                        composer = { ChatComposer(onSubmit = {}) },
                    ) {
                        Text("Hidden list", TextType.Body)
                    }
                }
            }
            onNodeWithText("No messages yet").assertExists()
            onNodeWithText("Hidden list").assertDoesNotExist()
            onNodeWithContentDescription("Message input").assertExists()
            onNodeWithContentDescription("Send message").assertExists()
        }
    }

    @Test
    fun chatMessagesRenderSenderNamesBubblesMetadataAndSystemNotice() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatLayout(density = ChatDensity.Spacious) {
                        ChatMessageList(density = ChatDensity.Spacious) {
                            ChatMessage(
                                sender = ChatSender.Assistant,
                                name = "Assistant",
                                avatar = { Avatar(name = "A", size = AvatarSize.Sm) },
                            ) {
                                ChatMessageBubble(
                                    name = "Assistant",
                                    metadata = { ChatMessageMetadata(timestamp = { Text("9:20", TextType.Supporting) }) },
                                ) {
                                    Text("Hello there", TextType.Body)
                                }
                            }
                            ChatSystemMessage("Today", variant = ChatSystemVariant.Divider, icon = C5Icons.Info)
                            ChatMessage(
                                sender = ChatSender.User,
                                name = "You",
                                metadata = { ChatMessageMetadata(status = ChatMessageStatus.Read) },
                            ) {
                                ChatMessageBubble(group = ChatMessageGroup.First) {
                                    Text("Hi back", TextType.Body)
                                }
                                ChatMessageBubble(group = ChatMessageGroup.Last, variant = ChatMessageBubbleVariant.Ghost) {
                                    Text("Are you there?", TextType.Body)
                                }
                            }
                        }
                    }
                }
            }
            onNodeWithText("Hello there").assertExists()
            onNodeWithText("Hi back").assertExists()
            onNodeWithText("Are you there?").assertExists()
            onNodeWithText("Today").assertExists()
            onNodeWithText("9:20").assertExists()
            onNodeWithText("Read").assertExists()
        }
    }

    @Test
    fun chatMetadataShowsErrorStatusAndSystemMessageDefault() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatMessage(sender = ChatSender.User) {
                        ChatMessageBubble {
                            Text("Draft", TextType.Body)
                        }
                        ChatMessageMetadata(status = ChatMessageStatus.Error)
                    }
                    ChatSystemMessage("Conversation started")
                }
            }
            onNodeWithText("Failed").assertExists()
            onNodeWithText("Conversation started").assertExists()
        }
    }

    @Test
    fun chatComposerTypesAndSubmitsMessage() {
        val message = mutableStateOf("")
        var submitted: String? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatComposer(
                        value = message.value,
                        onChange = { message.value = it },
                        onSubmit = {
                            submitted = it
                            message.value = ""
                        },
                    )
                }
            }
            onNodeWithContentDescription("Send message").assertExists()
            onNodeWithText("Type a message…").assertExists()
            onNodeWithContentDescription("Message input").performTextInput("Hello world")
            onNodeWithText("Type a message…").assertDoesNotExist()
            onNodeWithContentDescription("Send message").performClick()
            onNodeWithText("Type a message…").assertExists()
        }
        assertEquals("Hello world", submitted)
    }

    @Test
    fun chatComposerShowsStopButtonAndDictationButton() {
        var stopped = 0
        var dictated = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatComposer(
                        onSubmit = {},
                        isStopShown = true,
                        onStop = { stopped++ },
                        footerActions = {
                            ChatDictationButton(onClick = { dictated++ }, isActive = true)
                        },
                    )
                }
            }
            onNodeWithContentDescription("Stop generating").performClick()
            onNodeWithContentDescription("Stop dictation").performClick()
        }
        assertEquals(1, stopped)
        assertEquals(1, dictated)
    }

    @Test
    fun chatComposerUncontrolledClearsAfterSubmit() {
        var submitted: String? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatComposer(onSubmit = { submitted = it })
                }
            }
            onNodeWithContentDescription("Message input").performTextInput("Draft")
            onNodeWithContentDescription("Send message").performClick()
            onNodeWithText("Type a message…").assertExists()
            onNodeWithContentDescription("Message input").performTextInput("Second")
            onNodeWithContentDescription("Send message").performClick()
        }
        assertEquals("Second", submitted)
    }

    @Test
    fun chatComposerEnterSubmitsAndShiftEnterInsertsNewline() {
        val message = mutableStateOf("")
        val submitted = mutableListOf<String>()
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatComposer(
                        value = message.value,
                        onChange = { message.value = it },
                        onSubmit = {
                            submitted += it
                            message.value = ""
                        },
                    )
                }
            }
            val input = onNodeWithContentDescription("Message input")
            input.performTextInput("Hello")
            input.performKeyInput { pressKey(Key.Enter) }
            onNodeWithText("Type a message…").assertExists()
            assertEquals(listOf("Hello"), submitted)

            input.performTextInput("Line 1")
            input.performKeyInput {
                withKeyDown(Key.ShiftLeft) { pressKey(Key.Enter) }
            }
            input.performTextInput("Line 2")
            assertEquals("Line 1\nLine 2", message.value)
            assertEquals(listOf("Hello"), submitted)

            input.performKeyInput { pressKey(Key.Enter) }
            assertEquals(listOf("Hello", "Line 1\nLine 2"), submitted)
        }
    }

    @Test
    fun chatComposerDisabledPreventsSubmission() {
        var submitted: String? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    ChatComposer(
                        onSubmit = { submitted = it },
                        isDisabled = true,
                        value = "Blocked",
                        onChange = {},
                    )
                }
            }
            onNodeWithContentDescription("Send message").performClick()
        }
        assertNull(submitted)
    }
}
