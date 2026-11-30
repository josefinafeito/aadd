# Servidor XML-RPC mínimo que imita la API externa de Odoo, para probar el cliente Java.
from xmlrpc.server import SimpleXMLRPCServer, SimpleXMLRPCRequestHandler
import threading, time

DB = {"res.partner": [
    {"id": 1, "name": "Ana Núñez", "email": "ana@taller.gal", "phone": "600111222"},
    {"id": 2, "name": "Luis Vázquez", "email": "luis@taller.gal", "phone": False},
    {"id": 3, "name": "Talleres O Rápido", "email": "info@orapido.gal", "phone": "600333444"},
]}
NEXT = {"res.partner": 4}

class Common:
    def version(self): return {"server_version": "17.0"}
    def authenticate(self, db, login, password, agent):
        return 7 if login == "admin" and password == "admin" else False
    login = authenticate  # alias

class Obj:
    def execute_kw(self, db, uid, password, model, method, args, kwargs=None):
        kwargs = kwargs or {}
        rows = DB.setdefault(model, [])
        if method == "search_count":
            return len(_filter(rows, args[0] if args else []))
        if method == "search":
            return [r["id"] for r in _filter(rows, args[0] if args else [])]
        if method == "search_read":
            dom = args[0] if args else []
            fields = kwargs.get("fields")
            out = _filter(rows, dom)
            if fields: out = [{k: r.get(k, False) for k in ["id"] + fields} for r in out]
            lim = kwargs.get("limit")
            return out[:lim] if lim else out
        if method == "read":
            ids = args[0]; fields = kwargs.get("fields")
            out = [r for r in rows if r["id"] in ids]
            if fields: out = [{k: r.get(k, False) for k in ["id"] + fields} for r in out]
            return out
        if method == "create":
            vals = dict(args[0]); vals["id"] = NEXT[model]; NEXT[model] += 1
            rows.append(vals); return vals["id"]
        if method == "write":
            ids, vals = args[0], args[1]
            for r in rows:
                if r["id"] in ids: r.update(vals)
            return True
        if method == "unlink":
            ids = args[0]; DB[model] = [r for r in rows if r["id"] not in ids]; return True
        raise Exception("método no soportado: " + method)

def _filter(rows, domain):
    # dominio Odoo mínimo: [["campo","operador",valor], ...] con = e ilike
    out = rows
    for cond in domain:
        if not isinstance(cond, list): continue
        f, op, v = cond
        if op == "=": out = [r for r in out if r.get(f) == v]
        elif op == "ilike": out = [r for r in out if v.lower() in str(r.get(f, "")).lower()]
    return out

def serve(path, handler):
    class H(SimpleXMLRPCRequestHandler): rpc_paths = (path,)
    s = SimpleXMLRPCServer(("localhost", 8069 if path.endswith("common") else 8070),
                           requestHandler=H, allow_none=True, logRequests=False)
    s.register_instance(handler)
    s.serve_forever()

# Odoo expone /xmlrpc/2/common y /xmlrpc/2/object en el mismo puerto; aquí uno por puerto para simplificar.
threading.Thread(target=serve, args=("/xmlrpc/2/common", Common()), daemon=True).start()
threading.Thread(target=serve, args=("/xmlrpc/2/object", Obj()), daemon=True).start()
print("odoo-fake en 8069 (common) y 8070 (object)")
import sys; sys.stdout.flush()
while True: time.sleep(60)
