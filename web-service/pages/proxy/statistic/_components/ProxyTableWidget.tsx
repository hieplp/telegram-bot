import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import React, {useEffect} from "react";
import Proxy from "@/shared/types/proxy.t";
import ProxyService from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";
import ProxyTable from "@/pages/proxy/list/_components/ProxyTable";
import Link from "next/link";

export default function ProxyTableWidget() {

  const [proxies, setProxies] = React.useState<Proxy[]>([]);

  const [loading, setLoading] = React.useState(false);

  useEffect(() => {
    handleSearch();
  }, []);

  const handleSearch = () => {
    setLoading(true);
    ProxyService.getProxies({
      pageNo: 1,
      pageSize: 5
    })
      .then((data) => setProxies(data.list))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between items-center">
        <div className="box-title">
          Proxies
        </div>

        <div className="">
          <Link
            href={"/proxy/list"}
            className="text-[0.75rem] px-2 font-normal text-[#8c9097] dark:text-white/50 hover:underline hover:text-primary"
          >
            View All
          </Link>
        </div>

      </div>

      <div className="box-body !p-0">
        <ProxyTable
          proxies={proxies}
          currentPage={1}
        />
      </div>

    </FullWidthLayout>
  )
}
