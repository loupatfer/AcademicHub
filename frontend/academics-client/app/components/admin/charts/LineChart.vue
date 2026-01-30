<script setup>
import {
  ref,
  watch,
  onMounted,
  onBeforeUnmount,
  computed,
  nextTick,
} from "vue";

const props = defineProps({
  series: {
    type: Array,
    required: true,
    // Format: [{ name: 'Series Name', data: [10, 20, 30] }]
  },
  categories: {
    type: Array,
    required: true,
    // Format: ['Jan', 'Feb', 'Mar']
  },
  height: {
    type: Number,
    default: 350,
  },
  title: {
    type: String,
    default: "",
  },
  showToolbar: {
    type: Boolean,
    default: true,
  },
});

const { getAreaChartOptions, chartColors } = useApexCharts();

const chartRef = ref(null);
const ApexCharts = ref(null);
const chartInstance = ref(null);

const chartOptions = computed(() => {
  const baseOptions = getAreaChartOptions({ height: props.height });

  const options = {
    ...baseOptions,
    chart: {
      ...baseOptions.chart,
      id: "line-chart-" + Math.random().toString(36).substr(2, 9),
      toolbar: {
        ...baseOptions.chart.toolbar,
        show: props.showToolbar,
      },
    },
    xaxis: {
      ...baseOptions.xaxis,
      categories: props.categories,
    },
    colors: chartColors,
  };

  // Only add title if provided (ApexCharts doesn't like undefined properties)
  if (props.title) {
    options.title = {
      text: props.title,
      align: "left",
      style: {
        fontFamily: "ui-monospace, monospace",
        fontSize: "14px",
        fontWeight: "bold",
      },
    };
  }

  return options;
});

onMounted(async () => {
  if (import.meta.client) {
    const mod = await import("apexcharts");
    ApexCharts.value = mod.default || mod;
    await nextTick();
    renderChart();
  }
});

onBeforeUnmount(() => {
  if (chartInstance.value) {
    chartInstance.value.destroy();
    chartInstance.value = null;
  }
});

watch(
  [() => props.series, () => props.categories],
  () => {
    if (chartInstance.value) {
      chartInstance.value.updateOptions(chartOptions.value);
      chartInstance.value.updateSeries(props.series);
    }
  },
  { deep: true },
);

function renderChart() {
  if (chartRef.value && ApexCharts.value) {
    if (chartInstance.value) {
      chartInstance.value.destroy();
    }

    // Ensure the element is still in DOM and visible
    if (!chartRef.value.isConnected) return;

    chartInstance.value = new ApexCharts.value(chartRef.value, {
      ...chartOptions.value,
      series: props.series,
    });
    chartInstance.value.render();
  }
}

defineExpose({
  refresh: renderChart,
});
</script>

<template>
  <div ref="chartRef" class="w-full"></div>
</template>
