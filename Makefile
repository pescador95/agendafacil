.PHONY: setup cluster ingress gatewayapi teardown

gateway: setup gatewayapi
ingress: setup ingress
setup: cluster

cluster:
	@kind create cluster --config kubernetes/config/config.yaml
	
ingress:
	@kubectl apply -f kubernetes/ingress/ingress-nginx-kind.yaml
	@kubectl wait --namespace ingress-nginx \
		--for=condition=ready pod \
		--selector=app.kubernetes.io/component=controller \
		--timeout=300s
			
gatewayapi:
	# Aplica CRDs do Gateway API
	@kubectl apply -f https://github.com/kubernetes-sigs/gateway-api/releases/download/v0.5.1/standard-install.yaml
	@kubectl wait --for=condition=Established --timeout=60s crd/gatewayclasses.gateway.networking.k8s.io
	@kubectl wait --for=condition=Established --timeout=60s crd/gateways.gateway.networking.k8s.io
	@kubectl wait --for=condition=Established --timeout=60s crd/httproutes.gateway.networking.k8s.io
	@kubectl wait --for=condition=ready pod -l app.kubernetes.io/component=webhook -n gateway-system --timeout=300s		

teardown:
	@echo "Deleting namespace agendafacil..."
	@kubectl get namespace agendafacil >/dev/null 2>&1 && kubectl delete namespace agendafacil || echo "Namespace agendafacil not found."
	@echo "Deleting Kind cluster agendafacil-cluster..."
	@kind get clusters | grep -q agendafacil-cluster && kind delete cluster --name agendafacil-cluster || echo "Cluster agendafacil-cluster not found."
