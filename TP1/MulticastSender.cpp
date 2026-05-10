// MulticastSender.cpp
// Usage : ./MulticastSender <adresse_multicast> <port>

#include <iostream>
#include <string>
#include <cstring>
#include <cstdlib>
#include <unistd.h>
#include <arpa/inet.h>
#include <sys/socket.h>
#include <netinet/in.h>

int main(int argc, char* argv[]) {
    if (argc != 3) {
        std::cerr << "Usage: " << argv[0] << " <adresse_multicast> <port>" << std::endl;
        return 1;
    }

    const char* group = argv[1];
    int port = std::atoi(argv[2]);

    int sock = socket(AF_INET, SOCK_DGRAM, 0);
    if (sock < 0) {
        perror("socket");
        return 1;
    }

    // Le TTL par défaut est 1, on peut éventuellement le modifier :
    // unsigned char ttl = 2;
    // setsockopt(sock, IPPROTO_IP, IP_MULTICAST_TTL, &ttl, sizeof(ttl));

    // On rejoint également le groupe pour que la boucle de routage fonctionne bien,
    // même si l'émetteur n'est pas obligé d'y appartenir.
    ip_mreq mreq{};
    inet_pton(AF_INET, group, &mreq.imr_multiaddr);
    mreq.imr_interface.s_addr = INADDR_ANY;
    setsockopt(sock, IPPROTO_IP, IP_ADD_MEMBERSHIP, &mreq, sizeof(mreq));

    std::string line;
    std::cout << "Begin typing (return to send, Ctrl-D to quit):" << std::endl;
    while (std::getline(std::cin, line)) {
        sockaddr_in group_addr{};
        group_addr.sin_family = AF_INET;
        group_addr.sin_port = htons(port);
        inet_pton(AF_INET, group, &group_addr.sin_addr);

        sendto(sock, line.c_str(), line.size(), 0,
               (sockaddr*)&group_addr, sizeof(group_addr));
    }

    setsockopt(sock, IPPROTO_IP, IP_DROP_MEMBERSHIP, &mreq, sizeof(mreq));
    close(sock);
    return 0;
}