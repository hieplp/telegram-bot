import React, {useMemo} from "react";
import {ApexOptions} from "apexcharts";
import dynamic from "next/dynamic";
import {ProxyStatisticRes} from "@/services/proxy.service";

const ReactApexChart = dynamic(() => import("react-apexcharts"), {ssr: false});

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProxyCircleChartProps {
  statistic: ProxyStatisticRes
}

export default function ProxyCircleChart({
                                           statistic
                                         }: ProxyCircleChartProps) {

  const options: ApexOptions = {
    chart: {
      events: {
        mounted: (chart: any) => {
          chart.windowResizeHandler();
        }
      },
      type: 'donut'
    },
    dataLabels: {
      enabled: false,
    },
    labels: ['Active', 'Inactive', 'Expired', 'Soon Expired'],

    legend: {
      show: true,
      position: 'bottom',
    },
    stroke: {
      show: true,
      curve: 'smooth',
      lineCap: 'round',
      colors: ["#fff"],
      width: 0,
      dashArray: 0,
    },
    plotOptions: {
      pie: {
        expandOnClick: false,
        donut: {
          size: '82%',
          labels: {
            show: true,
            total: {
              showAlways: true,
              show: true,
            },
            name: {
              show: true,
              fontSize: '20px',
              color: '#495057',
              offsetY: -4
            },
            value: {
              show: true,
              fontSize: '18px',
              color: undefined,
              offsetY: 8,
              formatter: function (val: any) {
                return val + "%";
              }
            },
          }
        }
      }
    },
    colors: [
      "rgb(38, 191, 148)",
      "rgb(138,136,136)",
      "rgb(236,4,41)",
      "rgb(245, 184, 73)",
    ],
  }

  const series = useMemo(() => {
    return [statistic.active, statistic.inactive, statistic.expired, statistic.soonExpired]
  }, [statistic]);

  return (
    <div className="box">

      <div className="box-header justify-between">
        <div className="box-title">
          Circle Chart
        </div>
      </div>

      <div className="box-body overflow-hidden">
        <ReactApexChart
          options={options}
          series={series}
          type="donut"
          height={250}
        />
        {/*<ProxyChartData/>*/}
      </div>
    </div>
  )
}
