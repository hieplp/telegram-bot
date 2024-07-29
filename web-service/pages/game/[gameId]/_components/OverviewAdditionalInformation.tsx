import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";

interface OverviewAdditionalInformationProps {
  data: { key: string, value: string }[]
}

export default function OverviewAdditionalInformation({data}: OverviewAdditionalInformationProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Additional Information
        </div>
      </div>

      <div className="box-body">
        <ul className="list-group">
          {data.map((item) => (
            <OverviewField label={item.key} key={item.key}>
              {item.value}
            </OverviewField>
          ))}
        </ul>
      </div>

    </FullWidthLayout>
  )
}
