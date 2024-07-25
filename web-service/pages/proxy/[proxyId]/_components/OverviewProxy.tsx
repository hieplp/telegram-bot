import Proxy from "@/shared/types/proxy.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import DateUtil from "@/shared/utils/date.util";
import Link from "next/link";
import {ExpiredAtColumn} from "@/pages/proxy/create/_components/ExpiredAtColumn";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface OverviewFieldProps {
  label: string;
  children: React.ReactNode;
}

const OverviewField = ({label, children}: OverviewFieldProps) => {
  return (
    <li className="list-group-item">
      <div className="flex flex-wrap items-center">
        <div className="me-4 font-semibold w-1/5 text-right">
          {label}
        </div>
        <div className="text-[0.75rem] text-[#8c9097] dark:text-white/50">
          {children}
        </div>
      </div>
    </li>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface OverviewProxyProps {
  proxy: Proxy
}

export default function OverviewProxy({
                                        proxy
                                      }: OverviewProxyProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Proxy
        </div>
      </div>

      <div className="box-body">

        <ul className="list-group">
          <OverviewField label={"Host"}>
            {proxy.host}
          </OverviewField>

          <OverviewField label={"Port"}>
            {proxy.port}
          </OverviewField>

          <OverviewField label={"Username"}>
            {proxy.username}
          </OverviewField>

          <OverviewField label={"Password"}>
            {proxy.password}
          </OverviewField>

          <OverviewField label={"Type"}>
            {proxy.type}
          </OverviewField>

          <OverviewField label={"Location"}>
            {proxy.location}
          </OverviewField>

          <OverviewField label={"Shop"}>
            <Link
              aria-label="anchor"
              href={`/shop/${proxy.shop?.shopId}`}
              className="text-primary"
            >
              {proxy.shop?.name}
            </Link>
          </OverviewField>

          <OverviewField label={"Created At"}>
            {DateUtil.toFormattedString(proxy.createdAt)}
          </OverviewField>

          <OverviewField label={"Expired At"}>
            <ExpiredAtColumn expiredAt={proxy.expiredAt}/>
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>

  )
}
