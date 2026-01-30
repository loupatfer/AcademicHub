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
    // Format: [44, 55, 13, 43, 22] (values)
  },
  labels: {
    type: Array,
    required: true,
    // Format: ['Category A', 'Category B', ...]
  },
  height: {
    type: Number,
    default: 300,
  },
  title: {
    type: String,
    default: "",
  },
  donut: {
    type: Boolean,
    default: true,
  },
  legendPosition: {
    type: String,
    default: "bottom",
    validator: (v) => ["top", "right", "bottom", "left"].includes(v),
  },
});

const { getPieChartOptions, chartColors } = useApexCharts();

const chartRef = ref(null);
const ApexCharts = ref(null);
const chartInstance = ref(null);

const chartOptions = computed(() => {
  const baseOptions = getPieChartOptions({
    height: props.height,
    donut: props.donut,
    legendPosition: props.legendPosition,
  });

  const options = {
    ...baseOptions,
    chart: {
      ...baseOptions.chart,
      id: "pie-chart-" + Math.random().toString(36).substr(2, 9),
      type: props.donut ? "donut" : "pie",
    },
    labels: props.labels,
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
  [() => props.series, () => props.labels],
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
