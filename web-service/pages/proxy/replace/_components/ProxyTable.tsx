import ReplaceProxyData from "@/pages/proxy/replace/_types/ReplaceProxyData";
import React from "react";


const ProxyTableHeader = () => {
  return (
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
      <th scope="col" className="text-center">Password</th>
      <th scope="col" className="text-center">Old Host</th>
      {/*<th scope="col" className="text-center">Status</th>*/}
    </tr>
    </thead>
  )
}

interface ProxyTableRowProps {
  proxy: ReplaceProxyData,
  index: number
}

const ProxyTableRow = ({proxy, index}: ProxyTableRowProps) => {
  return (
    <tr
      className="border-t hover:bg-gray-200 dark:hover:bg-light"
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
      <td className="">{proxy.password}</td>
      <td className="">{proxy.oldHost}</td>
    </tr>
  )

}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProxyTableBodyProps {
  proxies: ReplaceProxyData[]
}

const ProxyTableBody = ({proxies}: ProxyTableBodyProps) => {
  return (
    <tbody>

    {proxies.length === 0 && (
      <tr>
        <td colSpan={8}>
          <p className="text-center">
            List is empty
          </p>
        </td>
      </tr>
    )}

    {proxies.map((proxy, index) => (
      <ProxyTableRow
        key={Math.random()}
        proxy={proxy}
        index={index}
      />
    ))}
    </tbody>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProxyTableProps {
  proxies: ReplaceProxyData[]
}

export default function ProxyTable({proxies}: ProxyTableProps) {
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">
        <ProxyTableHeader/>
        <ProxyTableBody
          proxies={proxies}
        />
      </table>
    </div>
  )
}
