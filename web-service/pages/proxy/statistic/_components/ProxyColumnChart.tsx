import React, {useMemo} from "react";
import {ApexOptions} from "apexcharts";
import dynamic from "next/dynamic";
import {ProxyStatisticRes} from "@/services/proxy.service";

const ReactApexChart = dynamic(() => import("react-apexcharts"), {ssr: false});

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProxyColumnChartProps {
  statistic: ProxyStatisticRes
}

export default function ProxyColumnChart({statistic}: ProxyColumnChartProps) {

  const options: ApexOptions = {
    chart: {
      height: 320,
      type: 'bar',
      events: {
        click: function (_chart, _w, _e) {
        },
        mounted: (chart) => {
          chart.windowResizeHandler();
        }
      },

    },
    colors: [
      "rgb(38, 191, 148)",
      "rgb(138, 136, 136)",
      "rgb(236, 4, 41)",
      "rgb(245, 184, 73)",
    ],
    plotOptions: {
      bar: {
        // columnWidth: '45%',
        distributed: true,
      }
    },
    dataLabels: {
      enabled: false
    },
    labels: ['Active', 'Inactive', 'Expired', 'Soon Expired'],
    legend: {
      show: false
    },
    grid: {
      borderColor: '#f2f5f7',
    },
    xaxis: {
      categories: [
        'Active', 'Inactive', 'Expired', 'Soon Expired'
      ],
      labels: {
        style: {
          colors: [
            "rgb(38, 191, 148)",
            "rgb(138, 136, 136)",
            "rgb(236, 4, 41)",
            "rgb(245, 184, 73)",
          ],
          fontSize: '12px'
        }
      }
    },
    yaxis: {
      labels: {
        show: true,
        style: {
          colors: "#8c9097",
          fontSize: '11px',
          fontWeight: 600,
          cssClass: 'apexcharts-yaxis-label',
        },
      }
    }
  };

  const series = useMemo(() => {
    return [{
      data: [
        statistic.active,
        statistic.inactive,
        statistic.expired,
        statistic.soonExpired
      ]
    }]
  }, [statistic]);

  return (
    <div className="box">

      <div className="box-header justify-between">
        <div className="box-title">
          Column Chart
        </div>
      </div>

      <div className="box-body overflow-hidden">
        <ReactApexChart
          options={options}
          series={series}
          type="bar"
          height={250}
        />
      </div>
    </div>
  )
}
