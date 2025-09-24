import { NavLink, Outlet } from "react-router";

export default function Layout(){
	return (
		<div className="p-m">
			<nav>
				<NavLink className="btn btn-outline-info m-1" to="/">Home</NavLink>
				<NavLink className="btn btn-outline-info m-1" to="/chat">Chat</NavLink>
				<NavLink className="btn btn-outline-info m-1" to="/chatstream">Chat Stream</NavLink>
				<NavLink className="btn btn-outline-info m-1" to="/documentmetadata">Document Metadata</NavLink>
			</nav>
			<main>
				<Outlet></Outlet>
			</main>
		</div>
	)
}