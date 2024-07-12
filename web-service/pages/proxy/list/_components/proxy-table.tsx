import React, {Fragment, useMemo} from "react";
import Link from "next/link";
import Proxy from "@/shared/types/proxy.t";
import ProxyStatus from "@/shared/constants/ProxyStatus";
import DateUtil from "@/shared/utils/date.util";
import ProxyType from "@/shared/constants/ProxyType";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({proxyId}: { proxyId: string }) => {
  return (
    <Fragment>

      <Link aria-label="anchor" href="/components/apps/jobs/job-details/"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary  me-2">
        <i className="ri-eye-line"></i>
      </Link>
      <Link aria-label="anchor" href="#!"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-info  me-2">
        <i className="ri-edit-line"></i>
      </Link>
      <Link aria-label="anchor" href="#!"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-danger">
        <i className="ri-delete-bin-line"></i>
      </Link>
    </Fragment>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const ExpiredAtColumn = ({expiredAt}: { expiredAt?: Date }) => {

  if (!expiredAt) {
    return (
      <p className="text-center text-danger">
        Not set
      </p>
    )
  }

  const color = useMemo(() => {
    const currentDate = new Date();

    // Show danger color if the expired date is less than the current date
    if (expiredAt < currentDate) {
      return "text-danger bg-danger/10"
    }

    // Show warning color if the expired date is less than 7 days
    const diff = Math.abs(expiredAt.getTime() - currentDate.getTime());
    const diffDays = Math.ceil(diff / (1000 * 3600 * 24));
    if (diffDays <= 7) {
      return "text-warning bg-warning/10";
    }

    return "text-success"
  }, [expiredAt])

  return (
    <span className={"badge text-md py-1 " + color}>
      <i className="bi bi-clock me-1"></i>
      {DateUtil.toFormattedString(expiredAt)}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const StatusColumn = ({status}: { status: string }) => {
  const color = useMemo(() => {
    if (status === ProxyStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProxyStatus.INACTIVE) {
      return "text-danger bg-danger/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [status])

  return (
    <span className={"badge text-md py-1 " + color}>
      {status}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const TypeColumn = ({type}: { type: string }) => {
  const color = useMemo(() => {
    if (type === ProxyType.HTTP) {
      return "text-success bg-success/10"
    } else if (type === ProxyType.SOCKS5) {
      return "text-danger bg-danger/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [type])

  return (
    <span className={"badge text-md py-1 " + color}>
      {type}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProxyTableProps {

}

export default function ProxyTable({}: ProxyTableProps) {

  const proxies = [
    {
      proxyId: "1",
      host: "192.169.1.1",
      port: 8080,
      username: "admin",
      password: "admin",
      type: ProxyType.HTTP,
      status: ProxyStatus.ACTIVE,
      createdAt: new Date(),
      expiredAt: new Date("2022-12-12"),
      profileCount: 10
    }
  ] as Proxy[];

  return (
    <div className="table-responsive">

      <table className="table table-hover whitespace-nowrap min-w-full">
        <thead>
        <tr>
          <th scope="row" className="!ps-6">
            <input
              className="form-check-input"
              type="checkbox"
              defaultValue=""
              aria-label="..."
            />
          </th>
          <th scope="col" className="text-center">#</th>
          <th scope="col" className="text-center">Host</th>
          <th scope="col" className="text-center">Port</th>
          <th scope="col" className="text-center">Username</th>
          <th scope="col" className="text-center">Type</th>
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Created Date</th>
          <th scope="col" className="text-center">Expires on</th>
          <th scope="col" className="text-center">Profiles</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        <tbody>

        {proxies.map((proxy, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={Math.random()}
          >
            <td className="!ps-6">
              <input
                className="form-check-input"
                type="checkbox"
                aria-label="..."
                defaultValue=""
                defaultChecked
              />
            </td>
            <td className="">{index + 1}</td>
            <td className="">{proxy.host}</td>
            <td className="">{proxy.port}</td>
            <td className="">{proxy.username}</td>
            <td className="">
              <TypeColumn type={proxy.type}/>
            </td>
            <td className="">
              <StatusColumn status={proxy.status}/>
            </td>
            <td className="">{DateUtil.toFormattedString(proxy.createdAt)}</td>
            <td className="">
              <ExpiredAtColumn expiredAt={proxy.expiredAt}/>
            </td>
            <td className="">{proxy.profileCount}</td>
            <td>
              <ActionGroup proxyId={proxy.proxyId}/>
            </td>
          </tr>
        ))}

        </tbody>
      </table>
    </div>
  )
}
