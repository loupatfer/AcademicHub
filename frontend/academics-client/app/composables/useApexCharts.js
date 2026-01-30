/**
 * Composable for ApexCharts configuration with brutalist theme
 */
export function useApexCharts() {
  // Brutalist color palette
  const colors = {
    primary: '#b45309',    // rust-600
    secondary: '#78716c',  // concrete-500
    accent: '#ea580c',     // rust-500
    background: '#fafaf9', // concrete-50
    text: '#292524',       // concrete-800
    grid: '#e7e5e4',       // concrete-200
    border: '#d6d3d1',     // concrete-300
  }

  // Chart color series
  const chartColors = [
    '#b45309', // rust-600
    '#78716c', // concrete-500
    '#ea580c', // rust-500
    '#44403c', // concrete-700
    '#c2410c', // rust-700
    '#a8a29e', // concrete-400
  ]

  /**
   * Get base chart options with brutalist styling
   */
  function getBaseOptions() {
    return {
      chart: {
        fontFamily: 'ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace',
        toolbar: {
          show: true,
          tools: {
            download: true,
            selection: false,
            zoom: false,
            zoomin: false,
            zoomout: false,
            pan: false,
            reset: false,
          },
        },
        background: 'transparent',
        animations: {
          enabled: true,
          easing: 'easeinout',
          speed: 800,
          animateGradually: {
            enabled: true,
            delay: 150
          },
          dynamicAnimation: {
            enabled: true,
            speed: 350
          }
        },
      },
      colors: chartColors,
      stroke: {
        width: 2,
      },
      grid: {
        borderColor: colors.grid,
        strokeDashArray: 0,
      },
      xaxis: {
        labels: {
          style: {
            colors: colors.secondary,
            fontSize: '11px',
            fontFamily: 'ui-monospace, monospace',
          },
        },
        axisBorder: {
          color: colors.border,
        },
        axisTicks: {
          color: colors.border,
        },
      },
      yaxis: {
        labels: {
          style: {
            colors: colors.secondary,
            fontSize: '11px',
            fontFamily: 'ui-monospace, monospace',
          },
        },
      },
      legend: {
        fontFamily: 'ui-monospace, monospace',
        fontSize: '12px',
        labels: {
          colors: colors.text,
        },
        markers: {
          width: 10,
          height: 10,
          radius: 0,
        },
      },
      tooltip: {
        theme: 'light',
        style: {
          fontSize: '12px',
          fontFamily: 'ui-monospace, monospace',
        },
      },
      dataLabels: {
        style: {
          fontFamily: 'ui-monospace, monospace',
          fontWeight: 'normal',
        },
      },
    }
  }

  /**
   * Get line chart options
   */
  function getLineChartOptions(options = {}) {
    return {
      ...getBaseOptions(),
      chart: {
        ...getBaseOptions().chart,
        type: 'line',
        height: options.height || 350,
      },
      stroke: {
        width: 2,
        curve: 'smooth',
      },
      markers: {
        size: 4,
        strokeWidth: 0,
        hover: {
          size: 6,
        },
      },
      ...options,
    }
  }

  /**
   * Get area chart options
   */
  function getAreaChartOptions(options = {}) {
    return {
      ...getBaseOptions(),
      chart: {
        ...getBaseOptions().chart,
        type: 'area',
        height: options.height || 350,
      },
      stroke: {
        width: 2,
        curve: 'smooth',
      },
      fill: {
        type: 'gradient',
        gradient: {
          shadeIntensity: 1,
          opacityFrom: 0.4,
          opacityTo: 0.1,
          stops: [0, 100],
        },
      },
      ...options,
    }
  }

  /**
   * Get bar chart options
   */
  function getBarChartOptions(options = {}) {
    return {
      ...getBaseOptions(),
      chart: {
        ...getBaseOptions().chart,
        type: 'bar',
        height: options.height || 350,
      },
      plotOptions: {
        bar: {
          borderRadius: 0,
          horizontal: options.horizontal || false,
          columnWidth: '60%',
        },
      },
      ...options,
    }
  }

  /**
   * Get pie/donut chart options
   */
  function getPieChartOptions(options = {}) {
    const isDonut = options.donut !== false
    return {
      ...getBaseOptions(),
      chart: {
        ...getBaseOptions().chart,
        type: isDonut ? 'donut' : 'pie',
        height: options.height || 300,
      },
      plotOptions: {
        pie: {
          donut: {
            size: isDonut ? '55%' : '0%',
            labels: {
              show: isDonut,
              name: {
                show: true,
                fontFamily: 'ui-monospace, monospace',
              },
              value: {
                show: true,
                fontFamily: 'ui-monospace, monospace',
                fontWeight: 'bold',
              },
              total: {
                show: isDonut,
                label: 'Total',
                fontFamily: 'ui-monospace, monospace',
              },
            },
          },
        },
      },
      stroke: {
        width: 2,
        colors: ['#fff'],
      },
      legend: {
        ...getBaseOptions().legend,
        position: options.legendPosition || 'bottom',
      },
      ...options,
    }
  }

  return {
    colors,
    chartColors,
    getBaseOptions,
    getLineChartOptions,
    getAreaChartOptions,
    getBarChartOptions,
    getPieChartOptions,
  }
}
