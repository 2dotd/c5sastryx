package io.c5s.astryx.catalog

import androidx.compose.runtime.Composable

/**
 * Inputs page — q2's scope: Button (+IconButton, ButtonGroup, ToggleButton), Checkbox (+List),
 * Radio, Switch, SegmentedControl, SelectableCardGroup, Slider, Stepper, Field (+InputGroup,
 * FormLayout), TextInput, TextArea, NumberInput, DateInput, TimeInput, FileInput, ListInput,
 * Selector (+Multi/Complex), Typeahead, Tokenizer, PowerSearch.
 */
@Composable
public fun InputsPage() {
    StubPage(
        title = "Inputs",
        scope = "Button, IconButton, ButtonGroup, ToggleButton, Checkbox, Radio, Switch, " +
            "SegmentedControl, SelectableCardGroup, Slider, Stepper, Field, TextInput, TextArea, " +
            "NumberInput, DateInput, TimeInput, FileInput, ListInput, Selector, Typeahead, " +
            "Tokenizer, PowerSearch.",
    )
}
