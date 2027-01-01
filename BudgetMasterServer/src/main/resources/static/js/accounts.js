$(document).ready(function()
{
    if($('#modalAccountNotDeletable').length)
    {
        $('#modalAccountNotDeletable').modal('open');
    }

    if($('#account-name').length)
    {
        document.getElementById('account-name').focus();
    }

    $('#account-name').on('change keydown paste input', function()
    {
        let accountName = $(this).val();
        document.getElementById('item-icon-fallback-name').innerText = accountName.charAt(0).toUpperCase();
    });

    $('.button-request-delete-account').click(function()
    {
        fetchAndShowModalContent(this.dataset.url, '#deleteModalContainerOnDemand', '#modalConfirmDelete', function(){});
    });

    if($(".datepicker").length)
    {
        initAccountDatePicker('account-start-datepicker', startDatePickerDefault);
        initAccountDatePicker('account-datepicker', startDate);
    }

    let interestRateInput = $('#account-interest-rate');
    if(interestRateInput.length)
    {
        interestRateInput.on('change keyup paste input', function()
        {
            validateInterestRate($(this).val());
        });

        interestRateInput.closest('form').on('submit', function(event)
        {
            if(!validateInterestRate(interestRateInput.val()))
            {
                event.preventDefault();
            }
        });
    }
});

// up to three digits, optionally followed by a comma or dot and any number of decimals (range 0-100 is checked by the server)
INTEREST_RATE_REGEX = new RegExp("^\\d{1,3}([.,]\\d+)?$");

function validateInterestRate(text)
{
    let id = 'account-interest-rate';
    let hiddenInput = document.getElementById('hidden-' + id);
    text = text.trim();

    if(text.length === 0)
    {
        removeTooltip(id);
        hiddenInput.value = '';
        return true;
    }

    if(text.match(INTEREST_RATE_REGEX) == null)
    {
        addTooltip(id, interestRateValidationMessage);
        hiddenInput.value = '';
        return false;
    }

    removeTooltip(id);
    hiddenInput.value = text.replace(',', '.');
    return true;
}

function initAccountDatePicker(elementId, defaultDate)
{
    let element = document.getElementById(elementId);
    if(element === null)
    {
        return;
    }

    M.Datepicker.init(element, {
        firstDay: 1,
        showClearBtn: true,
        defaultDate: defaultDate,
        autoClose: true,

        i18n: {
            // Strings and translations
            months: monthNames,
            monthsShort: monthNamesShort,
            weekdays: weekDays,
            weekdaysShort: weekDaysShort,
            weekdaysAbbrev: weekDaysLetters,

            // Buttons
            cancel: buttonCancel,
            done: buttonClose,

            // Accessibility labels
            labelMonthNext: '>',
            labelMonthPrev: '<'
        },

        // Formats
        format: 'dd.mm.yyyy',
        formatSubmit: 'dd.mm.yyyy',
    });
}
