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
});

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
