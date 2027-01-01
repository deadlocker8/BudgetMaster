$(document).ready(function()
{
    let container = document.getElementById('account-timeline-chart');
    if(container === null || timelineData.length === 0)
    {
        return;
    }

    // resolve the css variables of the current theme (light or dark)
    let style = getComputedStyle(document.body);
    let getColor = function(variableName)
    {
        return style.getPropertyValue(variableName).trim();
    };

    let textColor = getColor('--color-text');
    let gridColor = getColor('--color-grey-dark-almost-transparent');
    let todayColor = getColor('--color-red');

    let millisecondsPerDay = 24 * 60 * 60 * 1000;

    // one horizontal bar per account, starting at the start date and lasting until the end date
    let trace = {
        type: 'bar',
        orientation: 'h',
        y: timelineData.map(item => item.name),
        base: timelineData.map(item => item.start),
        // the bar length on a date axis is given in milliseconds; at least one day so that the bar is visible
        x: timelineData.map(item => Math.max(new Date(item.end) - new Date(item.start), millisecondsPerDay)),
        text: timelineData.map(item => item.label),
        textposition: 'auto',
        insidetextanchor: 'start',
        textfont: {
            color: timelineData.map(item => item.fontColor)
        },
        outsidetextfont: {
            color: textColor
        },
        hovertext: timelineData.map(item => item.hoverText),
        hoverinfo: 'text',
        marker: {
            color: timelineData.map(item => getColor(item.colorVariable))
        }
    };

    let layout = {
        height: Math.max(250, 120 + timelineData.length * 50),
        margin: {t: 30, b: 50, l: 20, r: 20},
        paper_bgcolor: 'rgba(0, 0, 0, 0)',
        plot_bgcolor: 'rgba(0, 0, 0, 0)',
        font: {
            color: textColor
        },
        showlegend: false,
        bargap: 0.3,
        xaxis: {
            type: 'date',
            tickformat: '%d.%m.%Y',
            gridcolor: gridColor
        },
        yaxis: {
            // first account at the top
            autorange: 'reversed',
            // the account name is already part of the bar text
            showticklabels: false
        },
        shapes: [
            {
                type: 'line',
                xref: 'x',
                yref: 'paper',
                x0: timelineToday,
                x1: timelineToday,
                y0: 0,
                y1: 1,
                line: {
                    color: todayColor,
                    width: 2,
                    dash: 'dot'
                }
            }
        ],
        annotations: [
            {
                xref: 'x',
                yref: 'paper',
                x: timelineToday,
                y: 1,
                yanchor: 'bottom',
                text: timelineTodayLabel,
                showarrow: false,
                font: {
                    color: todayColor
                }
            }
        ]
    };

    let config = {
        showSendToCloud: false,
        displaylogo: false,
        showLink: false,
        responsive: true
    };

    Plotly.newPlot(container, [trace], layout, config);
});
